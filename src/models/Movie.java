package models;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Movie implements Comparable<Movie> {
    private String name;
    private int year;
    private String description;
    private Director director;
    private List<CastMember> cast;

    public Movie(String name, int year, String description, Director director, List<CastMember> cast) {
        this.name = name;
        this.year = year;
        this.description = description;
        this.director = director;
        this.cast = new ArrayList<>(cast);
    }

    public String getName() {
        return name;
    }

    public int getYear() {
        return year;
    }

    public String getDescription() {
        return description;
    }

    public Director getDirector() {
        return director;
    }

    public List<CastMember> getCast() {
        return new ArrayList<>(cast);
    }

    public String getDirectorName() {
        return director.getFullName();
    }

    @Override
    public int compareTo(Movie o) {
        return this.name.compareToIgnoreCase(o.name);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Movie movie = (Movie) o;
        return year == movie.year
                && Objects.equals(name, movie.name)
                && Objects.equals(description, movie.description)
                && Objects.equals(director, movie.director);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, year, description, director);
    }

    @Override
    public String toString() {
        String castInfo = "";
        for (int i = 0; i < cast.size(); ++i) {
            castInfo += cast.get(i).toString();
            if (i < cast.size() - 1) {
                castInfo += ", ";
            }
        }
        return String.format("название: %s | год: %d | тип: %s | режиссер: %s | актеры: [%s]",
                name, year, description, director.getFullName(), castInfo);
    }
}
