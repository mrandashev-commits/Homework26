package interfaces;

import models.ActorRole;
import models.Movie;

import java.util.List;
import java.util.Map;

public interface MovieSearchable {
    List<Movie> searchByName(String titleQuery);

    List<Movie> searchByActor(String actorQuery);

    List<Movie> searchByDirector(String directorQuery);

    List<Movie> searchByYear(int year);

    Map<Movie, String> findMoviesAndRolesByActor(String actorQuery);

    List<ActorRole> getUniqueSortedActors();
}

