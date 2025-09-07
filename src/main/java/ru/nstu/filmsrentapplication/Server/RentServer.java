package ru.nstu.filmsrentapplication.Server;

import ru.nstu.filmsrentapplication.Exchange.*;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class RentServer {

    private static String ipAddress;
    private static int port;

    private static final ExecutorService executorService = Executors.newVirtualThreadPerTaskExecutor();
    private static int numberOfLastConnectedClient = 1;
    private static final ConcurrentHashMap<String, ClientHandler> clientHandlersMap = new ConcurrentHashMap<>();

    private volatile static boolean isRunning = true;

    private static RentsDAO rentsDao;
    private static final String DB_PATH = "FilmsRentDB.db";

    public static void main(String[] args) {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            isRunning = false;
            log("Получен сигнал о завершении");
            writeProperties();
            executorService.close();
            try {
                rentsDao.close();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            log("Работа сервера завершена");
        }));


        try {
            readProperties();
            rentsDao = new RentsDAO(DB_PATH);
        } catch (Exception e) {
            e.printStackTrace();
        }

        while (!checkPort(port)) port++;

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            log("Сервер запущен на порте: " + port);
            while (isRunning) {
                Socket socket = serverSocket.accept();
                String name = "Client " + numberOfLastConnectedClient++;
                executorService.submit(new ClientHandler(socket, name));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static boolean checkPort(int port) {
        try (ServerSocket ignored = new ServerSocket(port)) {
            return true;
        }
        catch (IOException e) {
            return false;
        }
    }

    private static void readProperties() {
        try (FileInputStream inputStream = new FileInputStream("server.properties")) {
            Properties properties = new Properties();
            properties.load(inputStream);

            ipAddress = properties.getProperty("server_ip", "localhost");
            port = Integer.parseInt(properties.getProperty("server_default_port", "5395"));
            log("Properties считаны");
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void writeProperties() {
        Properties properties = new Properties();
        properties.setProperty("server_ip", ipAddress);
        properties.setProperty("server_default_port", "5395");
        properties.setProperty("server_last_used_port", Integer.toString(port));

        try (FileOutputStream outputStream = new FileOutputStream("server.properties")) {
            properties.store(outputStream, "Properties for Server of FilmsRentApplications");
            log("Properties записасы");
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void log(String msg) {
        System.out.println("[Log] " + msg);
    }

    private static void sendDataToNewClient(ClientHandler clientHandler) {
        try {
            Vector<FilmDTO> films = rentsDao.getFilmsInfo();
            clientHandler.sendPacket(Packet.PacketType.FILMS_LIST_UPDATE, films);
            log("Список фильмов отправлен")    ;

            Vector<RentRecordDTO> vector2 = rentsDao.getAllClosedOrUnclosedRecords(false);
            for (var dto : vector2) {
                clientHandler.sendPacket(Packet.PacketType.RECORD_ADDITION, dto);
            }
            log("Записи отправлены");

        }
        catch (SQLException | IOException e) {
            e.printStackTrace();
        }
    }

    private static void forwardPacketToAll(Packet packet, ClientHandler exception) {
        for (var handler : clientHandlersMap.values()) {
            try {
                if (exception == handler) continue;
                handler.sendPacket(packet);
            }
            catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private static class ClientHandler implements Runnable {

        private final Socket socket;
        private ObjectOutputStream out;
        private ObjectInputStream in;
        private final String name;

        public ClientHandler(Socket socket, String name) {
            this.socket = socket;
            this.name = name;
        }

        @Override
        public void run() {
            try {
                out = new ObjectOutputStream(socket.getOutputStream());
                in = new ObjectInputStream(socket.getInputStream());

                clientHandlersMap.put(name, this);
                sendDataToNewClient(this);

                log("Подключен -> [" + name + "]");

                while (!Thread.currentThread().isInterrupted() && socket.isConnected() && !socket.isClosed()) {
                    try {
                        Packet inputPacket = (Packet) in.readObject();
                        log("Получен пакет" + inputPacket.toString());
                        resolvePacket(inputPacket);
                    }
                    catch (SocketException | EOFException ex) {
                        disconnect();
                    }
                    catch (IOException | SQLException |ClassNotFoundException e) {
                        e.printStackTrace();
                    }
                }
                out.close();
                in.close();
            }
            catch (Exception e) {
                e.printStackTrace();
                log("Отключен -> [" + name + "]");
            }
        }

        private void disconnect() throws IOException{
            socket.close();
            Thread.currentThread().interrupt();
            clientHandlersMap.remove(name);
            log("Отключен -> [" + name + "]");
        }

        private void sendPacket(Packet.PacketType type, Object data) throws IOException {
            sendPacket(new Packet(type, data));
        }

        private synchronized void sendPacket(Packet packet) throws IOException {
            out.writeObject(packet);
        }

        private void resolvePacket(Packet packet) throws IOException, SQLException{
            switch (packet.getType()) {
                case MESSAGE -> resolveMESSAGE(packet);
                case RECORD_ADDITION -> resolveRECORD_ADDITION(packet);
                case CLOSING_RECORD -> resolveCLOSING_RECORD(packet);
                case COMPLETED_RECORDS_REQUEST -> resolveCOMPLETED_RECORDS_REQUEST_RESPONSE(packet);
                case RESULTS_REQUEST -> resolveRESULTS_REQUEST(packet);
                case null, default -> log("Получен пакет с отсутсвующим/неподлежащим обработке типом");
            }
        }

        private void resolveMESSAGE(Packet packet) {
            System.out.println("[" + name + "]: " + packet.getData());
        }

        private void resolveRECORD_ADDITION(Packet packet) throws IOException, SQLException {
            if (!(packet.getData() instanceof RentRecordDTO)) throw new IOException("Wrong data type in RECORD_ADDITION packet");

            rentsDao.insertRecord((RentRecordDTO) packet.getData());
            forwardPacketToAll(packet, this);
        }

        private void resolveCLOSING_RECORD(Packet packet) throws IOException, SQLException{
            if (!(packet.getData() instanceof RentRecordDTO)) throw new IOException("Wrong data type in CLOSING_RECORD packet");

            rentsDao.setRecordClosed((RentRecordDTO) packet.getData());
            forwardPacketToAll(packet, this);
        }

        private void resolveCOMPLETED_RECORDS_REQUEST_RESPONSE(Packet packet) throws IOException, SQLException {
            if (!(packet.getData() instanceof RequestDataWithDatesDTO datesDTO)) throw new IOException("Wrong data type in CLOSING_RECORD packet");

            Vector<RentRecordDTO> vector = rentsDao.getClosedRecordsBetweenTwoDates(datesDTO.start, datesDTO.end);
            sendPacket(Packet.PacketType.COMPLETED_RECORDS_REQUEST, vector);
        }

        private void resolveRESULTS_REQUEST(Packet packet) throws IOException, SQLException {
            if (!(packet.getData() instanceof RequestDataWithDatesDTO datesDTO)) throw new IOException("Wrong data type in RESULTS_REQUEST packet");

            Vector<RentRecordDTO> vector = rentsDao.getClosedRecordsBetweenTwoDates(datesDTO.start, datesDTO.end);

            if (vector.isEmpty()) {
                log("Для запрошенного периода не найдено записей");
                return;
            }

            LocalDate minDate = LocalDate.MAX;
            LocalDate maxDate = LocalDate.MIN;
            int income = 0;
            int filmsRentsCount = vector.size();
            TreeMap<String, Integer> filmsCount = new TreeMap<>();

            for (var rent : vector) {
                if (rent.rentStartDate.isBefore(minDate)) minDate = rent.rentStartDate;
                if (rent.rentStartDate.isAfter(maxDate)) maxDate = rent.rentStartDate;
                income += rent.cost;
                filmsCount.put(rent.filmName, 1+filmsCount.getOrDefault(rent.filmName, 0));
            }

            ResultsDTO dto = new ResultsDTO (
                    minDate,
                    maxDate,
                    income,
                    filmsRentsCount,
                    filmsCount
            );

            sendPacket(Packet.PacketType.RESULTS_REQUEST, dto);
        }
    }
}
