package ru.nstu.filmsrentapplication.Exchange;

import java.io.Serializable;

public class FilmDTO implements Serializable {
    public final String filmName;
    public final int cost;
    public final int releaseYear;

    public FilmDTO(String filmName, int cost, int releaseYear) {
        this.filmName = filmName;
        this.cost = cost;
        this.releaseYear = releaseYear;
    }

    @Override
    public String toString() {
        return "FilmDTO{" +
                "filmName='" + filmName + '\'' +
                ", cost=" + cost +
                ", releaseYear=" + releaseYear +
                '}';
    }
}
