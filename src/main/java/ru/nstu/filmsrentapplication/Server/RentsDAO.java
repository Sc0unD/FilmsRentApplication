package ru.nstu.filmsrentapplication.Server;

import ru.nstu.filmsrentapplication.Exchange.FilmDTO;
import ru.nstu.filmsrentapplication.Exchange.RentRecordDTO;

import java.sql.*;
import java.time.LocalDate;
import java.util.*;

public class RentsDAO {
    private final Connection conn;

    public RentsDAO(String dbPath) throws SQLException {
        conn = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
    }

    public synchronized void insertRecord(RentRecordDTO dto) throws SQLException {
        String sql = """
                INSERT INTO rents (name, film, cost, rent_start_date, rent_end_date, is_rent_closed)
                VALUES (?, ?, ?, ?, ?, ?)""";

        try (PreparedStatement stat = conn.prepareStatement(sql)) {
            stat.setString(1, dto.renterName);
            stat.setInt(2, getFilmIdByName(dto.filmName));
            stat.setInt(3, dto.cost);
            stat.setString(4, dto.rentStartDate.toString());
            stat.setString(5, dto.rentEndDate.toString());
            stat.setBoolean(6, false);
            stat.executeUpdate();
        }
    }

    private synchronized int getFilmIdByName(String name) throws SQLException {
        String sql = "SELECT id FROM films WHERE film_name = ?";
        try (PreparedStatement stat = conn.prepareStatement(sql)) {
            stat.setString(1, name);
            ResultSet res = stat.executeQuery();
            if (!res.next()) throw new SQLException("No such film_name in table films");
            int id = res.getInt("id");
            res.close();
            return id;
        }
    }

    private synchronized String getFilmNameById(int id) throws SQLException{
        String sql = "SELECT film_name FROM films WHERE id = ?";
        try (PreparedStatement stat = conn.prepareStatement(sql)) {
            stat.setInt(1, id);
            ResultSet res = stat.executeQuery();
            if (!res.next()) throw new SQLException("No such id in table films");
            String name = res.getString("film_name");
            res.close();
            return name;
        }
    }

    public synchronized Vector<RentRecordDTO> getAllClosedOrUnclosedRecords(boolean isClosed)
    throws SQLException {
        String sql = "SELECT * FROM rents WHERE is_rent_closed = ?";
        try (PreparedStatement stat = conn.prepareStatement(sql)) {
            stat.setBoolean(1, isClosed);
            ResultSet res = stat.executeQuery();
            Vector<RentRecordDTO> vector = new Vector<>();
            while (res.next()) {
                RentRecordDTO dto = new RentRecordDTO(
                        res.getString("name"),
                        getFilmNameById(res.getInt("film")),
                        LocalDate.parse(res.getString("rent_start_date")),
                        LocalDate.parse(res.getString("rent_end_date")),
                        res.getInt("cost")
                );
                vector.add(dto);
            }
            res.close();
            return vector;
        }
    }

    public synchronized void setRecordClosed(RentRecordDTO dto) throws SQLException {
        String sql = """
                UPDATE rents
                SET is_rent_closed = TRUE
                WHERE name = ? AND film = ? AND rent_start_date = ? AND rent_end_date = ? AND cost = ?""";

        try (PreparedStatement stat = conn.prepareStatement(sql)) {
            stat.setString(1, dto.renterName);
            stat.setInt(2, getFilmIdByName(dto.filmName));
            stat.setString(3, dto.rentStartDate.toString());
            stat.setString(4, dto.rentEndDate.toString());
            stat.setInt(5, dto.cost);
            stat.executeUpdate();
        }
    }

    public synchronized Vector<FilmDTO> getFilmsInfo() throws SQLException {
        String sql = "SELECT * FROM films";
        try (Statement stat = conn.createStatement();
             ResultSet res = stat.executeQuery(sql)) {
            Vector<FilmDTO> filmDTOVector = new Vector<>();
            while (res.next()) {
                filmDTOVector.add(new FilmDTO(
                        res.getString("film_name"),
                        res.getInt("rent_cost_for_day"),
                        res.getInt("release_year")
                ));
            }
            return filmDTOVector;
        }
    }

    public synchronized void close() throws SQLException {
        conn.close();
    }

    public Vector<RentRecordDTO> getClosedRecordsBetweenTwoDates(LocalDate start, LocalDate end) throws SQLException {
        Vector<RentRecordDTO> vector = getAllClosedOrUnclosedRecords(true);
        vector.removeIf(dto -> dto.rentStartDate.isBefore(start) || dto.rentEndDate.isAfter(end));
        return vector;
    }
}
