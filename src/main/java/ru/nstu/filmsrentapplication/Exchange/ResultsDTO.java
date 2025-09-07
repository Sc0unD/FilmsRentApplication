package ru.nstu.filmsrentapplication.Exchange;

import java.time.LocalDate;
import java.util.Map;

public class ResultsDTO extends RequestDataWithDatesDTO {
    public final int totalIncome;
    public final int totalFilmsRentsAmount;
    public final Map<String, Integer> rentsCount;

    public ResultsDTO(LocalDate start,
                      LocalDate end,
                      int totalIncome,
                      int totalFilmsRentsAmount,
                      Map<String, Integer> rentsCount) {
        super(start, end);
        this.totalIncome = totalIncome;
        this.totalFilmsRentsAmount = totalFilmsRentsAmount;
        this.rentsCount = rentsCount;
    }

    @Override
    public String toString() {
        return "ResultsDTO{" +
                "totalIncome=" + totalIncome +
                ", totalFilmsRentsAmount=" + totalFilmsRentsAmount +
                ", rentsCount=" + rentsCount +
                '}';
    }
}
