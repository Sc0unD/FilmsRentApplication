package ru.nstu.filmsrentapplication.Exchange;

import java.io.Serializable;
import java.time.LocalDate;

public class RequestDataWithDatesDTO implements Serializable {

    public final LocalDate start;
    public final LocalDate end;

    public RequestDataWithDatesDTO(LocalDate start, LocalDate end) {
        this.start = start;
        this.end = end;
    }

    @Override
    public String toString() {
        return "RequestDataWithDatesDTO{" +
                "start=" + start +
                ", end=" + end +
                '}';
    }
}
