package ru.nstu.filmsrentapplication.Client.Management;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import ru.nstu.filmsrentapplication.Client.RecordTableRow;
import ru.nstu.filmsrentapplication.Exchange.FilmDTO;
import ru.nstu.filmsrentapplication.Exchange.RentRecordDTO;

import java.util.*;

public class DataRepository {

    private static class Holder {
        private static final DataRepository instance = new DataRepository();
    }

    public static DataRepository getInstance() {
        return Holder.instance;
    }

    private final ObservableList<RecordTableRow> recordTableRowObservableList;
    private final Map<String, FilmDTO> films;
    private final FilteredList<RecordTableRow> filteredList;
    private final SortedList<RecordTableRow> sortedList;

    private DataRepository() {
        recordTableRowObservableList = FXCollections.observableArrayList();
        filteredList = new FilteredList<>(recordTableRowObservableList);
        sortedList = new SortedList<>(filteredList);
        films = new TreeMap<>();
    }

    public synchronized void add(RecordTableRow tableRow) {
        recordTableRowObservableList.add(tableRow);
    }

    public synchronized void clear() {
        recordTableRowObservableList.clear();
    }

    public void add(RentRecordDTO record) {
        add(RecordTableRow.buildRecordRowFromDTO(record));
    }

    public void updateFilmsNames(Vector<FilmDTO> filmDTOVector) {
        films.clear();
        filmDTOVector.forEach(filmDTO -> films.put(
                filmDTO.filmName,
                filmDTO
        ));
    }

    public synchronized void removeRecord(RecordTableRow record) {
        recordTableRowObservableList.remove(record);
    }

    public void removeRecord(RentRecordDTO record) {
        removeRecord(RecordTableRow.buildRecordRowFromDTO(record));
    }

    public ObservableList<String> getFilmsNames() {
        return FXCollections.observableArrayList(films.keySet());
    }

    public int getFilmRentCost(String name) {
        return films.get(name).cost;
    }

    public int getFilmReleaseYear(String name) {
        return films.get(name).releaseYear;
    }

    public FilteredList<RecordTableRow> getFilteredList() {
        return filteredList;
    }

    public SortedList<RecordTableRow> getSortedList() {
        return sortedList;
    }
}
