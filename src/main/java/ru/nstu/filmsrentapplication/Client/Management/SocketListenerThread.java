package ru.nstu.filmsrentapplication.Client.Management;

import javafx.application.Platform;
import ru.nstu.filmsrentapplication.Exchange.*;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.net.SocketException;
import java.util.Vector;

import static ru.nstu.filmsrentapplication.Server.RentServer.log;

class SocketListenerThread extends Thread {
    private final Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private ServerDataListener listener;

    public SocketListenerThread(String ip, int port) throws IOException {
        this.socket = new Socket(ip, port);
    }

    public void setListener(ServerDataListener listener) {
        this.listener = listener;
    }

    public void disconnect() throws IOException {
        this.interrupt();
        socket.close();
        DataRepository.getInstance().clear();
        log("Отключено от сервера");
    }

    @Override
    public void run() {
        super.run();
        try {
            out = new ObjectOutputStream(socket.getOutputStream());
            in = new ObjectInputStream(socket.getInputStream());
            Packet inputPacket;
            while (!this.isInterrupted() && socket.isConnected() && !socket.isClosed()) {
                try {
                    inputPacket = (Packet)in.readObject();
                    log("Получен пакет" + inputPacket.toString());
                    resolvePacket(inputPacket);
                }
                catch (SocketException | EOFException e) {
                    log("Соединение с сервером потеряно");
                    disconnect();
                }
                catch (IOException | ClassNotFoundException e) {
                    e.printStackTrace();
                }
            }
            out.close();
            in.close();
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void sendPacketToServer(Packet.PacketType type, Object data) throws IOException{
        sendPacketToServer(new Packet(type, data));
    }

    private void sendPacketToServer(Packet packet) throws IOException{
        out.writeObject(packet);
        out.flush();
    }

    private void resolvePacket(Packet packet) throws IOException {
        switch (packet.getType()) {
            case MESSAGE -> resolveMESSAGE(packet);
            case RECORD_ADDITION -> resolveRECORD_ADDITION(packet);
            case CLOSING_RECORD -> resolveCLOSING_RECORD(packet);
            case FILMS_LIST_UPDATE -> resolveFILMS_LIST_UPDATE(packet);
            case COMPLETED_RECORDS_REQUEST -> resolveCOMPLETED_RECORDS_REQUEST_RESPONSE(packet);
            case RESULTS_REQUEST -> resolveRESULTS_REQUEST(packet);
            case null, default -> log("Получен пакет неизвестного/необрабатываемого типа");
        }
    }

    private void resolveMESSAGE(Packet packet) {
        System.out.println("[Сервер]: " + packet.getData());
    }

    private void resolveRECORD_ADDITION(Packet packet) throws IOException {
        if (!(packet.getData() instanceof RentRecordDTO)) throw new IOException("Wrong data type in RECORD_ADDITION packet");
        Platform.runLater(() -> DataRepository.getInstance().add((RentRecordDTO) packet.getData()));
    }

    private void resolveCLOSING_RECORD(Packet packet) throws IOException {
        if (!(packet.getData() instanceof RentRecordDTO)) throw new IOException("Wrong data type in CLOSING_RECORD packet");
        Platform.runLater(() -> DataRepository.getInstance().removeRecord((RentRecordDTO) packet.getData()));
    }

    @SuppressWarnings("unchecked")
    private void resolveFILMS_LIST_UPDATE(Packet packet) throws IOException {
        if (!(packet.getData() instanceof Vector<?>)) throw new IOException("Wrong data type in FILMS_LIST_UPDATE packet");
        Platform.runLater(() -> DataRepository.getInstance().updateFilmsNames((Vector<FilmDTO>) packet.getData()));
    }

    @SuppressWarnings("unchecked")
    private void resolveCOMPLETED_RECORDS_REQUEST_RESPONSE(Packet packet) throws IOException {
        if (!(packet.getData() instanceof Vector<?>)) throw new IOException("Wrong data type in COMPLETED_RECORDS_REQUEST packet");
        Platform.runLater(() -> listener.onServerDataReceived((Vector<RentRecordDTO>) packet.getData()));
    }

    private void resolveRESULTS_REQUEST(Packet packet) throws IOException {
        if ((!(packet.getData() instanceof ResultsDTO))) throw new IOException("Wrong data type in RESULTS_REQUEST packet");
        Platform.runLater(() -> listener.onServerDataReceived((ResultsDTO) packet.getData()));
    }

    public void sendRequestForCompletedRecords(RequestDataWithDatesDTO dto) throws IOException {
        sendPacketToServer(Packet.PacketType.COMPLETED_RECORDS_REQUEST, dto);
    }

    public void sendNewRecordToServer(RentRecordDTO dto) throws IOException {
        sendPacketToServer(Packet.PacketType.RECORD_ADDITION, dto);
    }

    public void sendClosedRecordToServer(RentRecordDTO dto) throws IOException {
        sendPacketToServer(Packet.PacketType.CLOSING_RECORD, dto);
    }

    public void sendResultsRequest(RequestDataWithDatesDTO dto) throws IOException {
        sendPacketToServer(Packet.PacketType.RESULTS_REQUEST, dto);
    }

}
