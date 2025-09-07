package ru.nstu.filmsrentapplication.Exchange;

import java.io.Serializable;
import java.time.LocalDate;

public class RentRecordDTO implements Serializable {
    public final String renterName;
    public final String filmName;
    public final LocalDate rentStartDate;
    public final LocalDate rentEndDate;
    public final int cost;

    public RentRecordDTO(String renterName, String filmName, LocalDate rentStartDate, LocalDate rentEndDate, int cost) {
        this.renterName = renterName;
        this.filmName = filmName;
        this.rentStartDate = rentStartDate;
        this.rentEndDate = rentEndDate;
        this.cost = cost;
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof RentRecordDTO other)) return false;

        return renterName.equals(other.renterName)
                && filmName.equals(other.filmName)
                && rentStartDate.equals(other.rentStartDate)
                && rentEndDate.equals(other.rentEndDate)
                && cost == other.cost;
    }

    @Override
    public String toString() {
        return "RentRecordDTO{" +
                "renterName='" + renterName + '\'' +
                ", filmName='" + filmName + '\'' +
                ", rentStartDate=" + rentStartDate +
                ", rentEndDate=" + rentEndDate +
                ", cost=" + cost +
                '}';
    }
}
