package ru.nstu.filmsrentapplication.Client.Management;

import ru.nstu.filmsrentapplication.Client.RecordTableRow;
import ru.nstu.filmsrentapplication.Exchange.RequestDataWithDatesDTO;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

import static ru.nstu.filmsrentapplication.Server.RentServer.log;

public class Manager {

    private String IP_ADDRESS;
    private int PORT_NUMBER;

    private SocketListenerThread listenerThread;

    public Manager() {
        readProperties();

    }

    public boolean connect() {
        if (listenerThread != null) return false;
        try {
            listenerThread = new SocketListenerThread(IP_ADDRESS,PORT_NUMBER);
            listenerThread.start();
            return true;
        }
        catch (IOException e) {
            log("Сервер не доступен");
            return false;
        }
    }

    public void close() {
        try {
            if (listenerThread != null) listenerThread.disconnect();
        }
        catch (IOException ignored) {}
        writeProperties();
    }

    private void readProperties() {
        try (FileInputStream inputStream = new FileInputStream("client.properties")) {
            Properties properties = new Properties();
            properties.load(inputStream);

            IP_ADDRESS = properties.getProperty("client_ip", "localhost");
            PORT_NUMBER = Integer.parseInt(properties.getProperty("server_port", "5395"));
            String pattern = properties.getProperty("date_format", "dd.MM.yyyy");
            RecordTableRow.setDateTimeFormatter(pattern);
            log("Properties считаны");
        }
        catch (IOException e) {
            e.printStackTrace();
        }

    }

    private void writeProperties() {
        Properties properties = new Properties();
        properties.setProperty("client_ip", IP_ADDRESS);
        properties.setProperty("server_port", Integer.toString(PORT_NUMBER));
        properties.setProperty("date_format", RecordTableRow.getDateFormatPattern());

        try (FileOutputStream outputStream = new FileOutputStream("client.properties")) {
            properties.store(outputStream, "Properties for Client of FilmsRentApplications");
            log("Properties записасы");
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void setListenerForSocketThread(ServerDataListener listener) {
        if (listenerThread != null) listenerThread.setListener(listener);
    }

    public void addRecord(RecordTableRow record) throws IOException {
        if (listenerThread != null) {
            listenerThread.sendNewRecordToServer(record.buildDTO());
            DataRepository.getInstance().add(record);
        }
    }

    public void setRecordClosed(RecordTableRow record) throws IOException {
        if (listenerThread != null) {
            DataRepository.getInstance().removeRecord(record);
            listenerThread.sendClosedRecordToServer(record.buildDTO());
        }
    }

    public void sendRequestForCompletedRecords(RequestDataWithDatesDTO dto) throws IOException {
        if (listenerThread != null) {
            listenerThread.sendRequestForCompletedRecords(dto);
        }
    }

    public void sendResultsRequest(RequestDataWithDatesDTO dto) throws IOException {
        if (listenerThread != null) {
            listenerThread.sendResultsRequest(dto);
        }
    }
}
