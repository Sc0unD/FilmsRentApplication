package ru.nstu.filmsrentapplication.Client.Management;

import ru.nstu.filmsrentapplication.Exchange.RentRecordDTO;
import ru.nstu.filmsrentapplication.Exchange.ResultsDTO;

import java.util.Vector;

public interface ServerDataListener {
    void onServerDataReceived(Vector<RentRecordDTO> dtoVector);
    void onServerDataReceived(ResultsDTO resultsDTO);
}
