package ru.nstu.filmsrentapplication.Exchange;

import java.io.Serializable;

public class Packet implements Serializable {

    public enum PacketType { MESSAGE, RECORD_ADDITION, CLOSING_RECORD, FILMS_LIST_UPDATE, COMPLETED_RECORDS_REQUEST, RESULTS_REQUEST}

    private final PacketType type;
    private final Object data;

    public Packet(PacketType type, Object data) {
        this.type = type;
        this.data = data;
    }

    public PacketType getType() {
        return type;
    }

    public Object getData() {
        return data;
    }

    @Override
    public String toString() {
        return "Packet{" +
                "type=" + type +
                ", data=" + data +
                '}';
    }
}
