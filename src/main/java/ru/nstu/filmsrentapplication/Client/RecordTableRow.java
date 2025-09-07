package ru.nstu.filmsrentapplication.Client;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import ru.nstu.filmsrentapplication.Client.Management.DataRepository;
import ru.nstu.filmsrentapplication.Exchange.RentRecordDTO;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class RecordTableRow {

    private static String dateFormatPattern = "dd.MM.yyyy";
    private static DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private final SimpleStringProperty renterName;
    private final SimpleStringProperty filmName;
    private final ObjectProperty<LocalDate> rentStart;
    private final ObjectProperty<LocalDate> rentEnd;
    private final SimpleIntegerProperty cost;
    private final SimpleIntegerProperty releaseYear;

    public RecordTableRow(String renterName, String filmName, LocalDate rentStart, LocalDate rentEnd, int cost) {
        this.renterName = new SimpleStringProperty(renterName);
        this.filmName = new SimpleStringProperty(filmName);
        this.rentStart = new SimpleObjectProperty<>(rentStart);
        this.rentEnd = new SimpleObjectProperty<>(rentEnd);
        this.cost = new SimpleIntegerProperty(cost);
        this.releaseYear = new SimpleIntegerProperty(DataRepository.getInstance().getFilmReleaseYear(filmName));
    }

    public static RecordTableRow buildRecordRowFromDTO(RentRecordDTO dto) {
        return new RecordTableRow(
                dto.renterName,
                dto.filmName,
                dto.rentStartDate,
                dto.rentEndDate,
                dto.cost
        );
    }

    public RentRecordDTO buildDTO() {
        return new RentRecordDTO(
                renterName.get(),
                filmName.get(),
                rentStart.get(),
                rentEnd.get(),
                cost.get()
        );
    }

    public static void setDateTimeFormatter(String pattern) {
        try {
            dateTimeFormatter = DateTimeFormatter.ofPattern(pattern);
            dateFormatPattern = pattern;
        }
        catch (IllegalArgumentException ignored) {
            dateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
            dateFormatPattern = "dd.MM.yyyy";
        }
    }

    public static DateTimeFormatter getDateTimeFormatter() {
        return dateTimeFormatter;
    }

    public static String getDateFormatPattern() {
        return dateFormatPattern;
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof RecordTableRow other)) return false;

        return getRenterName().equals(other.getRenterName()) &&
                getFilmName().equals(other.getFilmName()) &&
                getRentStart().equals(other.getRentStart()) &&
                getRentEnd().equals(other.getRentEnd()) &&
                getCost() == other.getCost() &&
                getReleaseYear() == other.getReleaseYear();
    }

    public String getRenterName() {
        return renterName.get();
    }

    public SimpleStringProperty renterNameProperty() {
        return renterName;
    }

    public String getFilmName() {
        return filmName.get();
    }

    public SimpleStringProperty filmNameProperty() {
        return filmName;
    }

    public LocalDate getRentStart() {
        return rentStart.get();
    }

    public ObjectProperty<LocalDate> rentStartProperty() {
        return rentStart;
    }

    public LocalDate getRentEnd() {
        return rentEnd.get();
    }

    public ObjectProperty<LocalDate> rentEndProperty() {
        return rentEnd;
    }

    public int getCost() {
        return cost.get();
    }

    public SimpleIntegerProperty costProperty() {
        return cost;
    }

    public int getReleaseYear() {
        return releaseYear.get();
    }

    public SimpleIntegerProperty releaseYearProperty() {
        return releaseYear;
    }


}
