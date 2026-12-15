package services;

import interfaces.MovieSearchable;
import interfaces.MovieSortable;
import models.ActorRole;
import models.CastMember;
import models.Movie;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class MovieCatalogService implements MovieSearchable, MovieSortable {
    private List<Movie> movies;

    public MovieCatalogService(List<Movie> movies) {
        this.movies = new ArrayList<>(movies);
    }

    public List<Movie> getAllMovies() {
        return new ArrayList<>(movies);
    }

    @Override
    public List<Movie> searchByName(String titleQuery) {
        String normalized = titleQuery.strip().toLowerCase();
        List<Movie> result = new ArrayList<>();
        for (Movie movie : movies) {
            if (movie.getName().toLowerCase().contains(normalized)) {
                result.add(movie);
            }
        }
        return result;
    }

    @Override
    public List<Movie> searchByActor(String actorQuery) {
        Map<String, List<Movie>> actorIndex = buildActorMoviesMap();
        String normalized = actorQuery.strip().toLowerCase();
        Set<Movie> uniqueResult = new HashSet<>();
        for (Map.Entry<String, List<Movie>> entry : actorIndex.entrySet()) {
            if (entry.getKey().contains(normalized)) {
                uniqueResult.addAll(entry.getValue());
            }
        }
        return new ArrayList<>(uniqueResult);
    }

    @Override
    public List<Movie> searchByDirector(String directorQuery) {
        Map<String, List<Movie>> directorIndex = buildDirectorMoviesMap();
        String normalized = directorQuery.strip().toLowerCase();
        Set<Movie> uniqueResult = new HashSet<>();
        for (Map.Entry<String, List<Movie>> entry : directorIndex.entrySet()) {
            if (entry.getKey().contains(normalized)) {
                uniqueResult.addAll(entry.getValue());
            }
        }
        return new ArrayList<>(uniqueResult);
    }

    @Override
    public List<Movie> searchByYear(int year) {
        Map<Integer, List<Movie>> yearIndex = buildYearMoviesMap();
        List<Movie> found = yearIndex.getOrDefault(year, new ArrayList<>());
        return new ArrayList<>(found);
    }

    @Override
    public Map<Movie, String> findMoviesAndRolesByActor(String actorQuery) {
        String normalized = actorQuery.strip().toLowerCase();
        Map<Movie, String> result = new HashMap<>();
        for (Movie movie : movies) {
            for (CastMember member : movie.getCast()) {
                if (member.getFullName().toLowerCase().contains(normalized)) {
                    result.put(movie, member.getFullName() + " - " + member.getRole());
                }
            }
        }
        return result;
    }

    @Override
    public List<ActorRole> getUniqueSortedActors() {
        Set<ActorRole> uniqueActors = new HashSet<>();
        for (Movie movie : movies) {
            for (CastMember member : movie.getCast()) {
                uniqueActors.add(new ActorRole(member.getFullName(), member.getRole()));
            }
        }
        List<ActorRole> sortedActors = new ArrayList<>(uniqueActors);
        Collections.sort(sortedActors);
        return sortedActors;
    }

    @Override
    public List<Movie> sortByYear(List<Movie> source, boolean ascending) {
        List<Movie> copy = new ArrayList<>(source);
        Comparator<Movie> comparator = Comparator.comparingInt(Movie::getYear);
        if (!ascending) {
            comparator = comparator.reversed();
        }
        copy.sort(comparator);
        return copy;
    }

    @Override
    public List<Movie> sortByName(List<Movie> source, boolean ascending) {
        List<Movie> copy = new ArrayList<>(source);
        Comparator<Movie> comparator = Comparator.comparing(Movie::getName, String.CASE_INSENSITIVE_ORDER);
        if (!ascending) {
            comparator = comparator.reversed();
        }
        copy.sort(comparator);
        return copy;
    }

    @Override
    public List<Movie> sortByDirector(List<Movie> source, boolean ascending) {
        List<Movie> copy = new ArrayList<>(source);
        Comparator<Movie> comparator = Comparator.comparing(Movie::getDirectorName, String.CASE_INSENSITIVE_ORDER);
        if (!ascending) {
            comparator = comparator.reversed();
        }
        copy.sort(comparator);
        return copy;
    }

    private Map<String, List<Movie>> buildActorMoviesMap() {
        Map<String, List<Movie>> map = new HashMap<>();
        for (Movie movie : movies) {
            for (CastMember member : movie.getCast()) {
                String actorKey = member.getFullName().toLowerCase();
                if (!map.containsKey(actorKey)) {
                    map.put(actorKey, new ArrayList<>());
                }
                map.get(actorKey).add(movie);
            }
        }
        return map;
    }

    private Map<String, List<Movie>> buildDirectorMoviesMap() {
        Map<String, List<Movie>> map = new HashMap<>();
        for (Movie movie : movies) {
            String directorKey = movie.getDirectorName().toLowerCase();
            if (!map.containsKey(directorKey)) {
                map.put(directorKey, new ArrayList<>());
            }
            map.get(directorKey).add(movie);
        }
        return map;
    }

    private Map<Integer, List<Movie>> buildYearMoviesMap() {
        Map<Integer, List<Movie>> map = new HashMap<>();
        for (Movie movie : movies) {
            int yearKey = movie.getYear();
            if (!map.containsKey(yearKey)) {
                map.put(yearKey, new ArrayList<>());
            }
            map.get(yearKey).add(movie);
        }
        return map;
    }
}

