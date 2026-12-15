package interfaces;

import models.Movie;

import java.util.List;

public interface MovieSortable {
    List<Movie> sortByYear(List<Movie> source, boolean ascending);

    List<Movie> sortByName(List<Movie> source, boolean ascending);

    List<Movie> sortByDirector(List<Movie> source, boolean ascending);
}

