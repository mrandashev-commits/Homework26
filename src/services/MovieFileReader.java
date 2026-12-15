package services;

import exceptions.MovieDataException;
import models.CastMember;
import models.Director;
import models.Movie;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class MovieFileReader {
    public List<Movie> readMovies(String filePath) throws MovieDataException {
        try {
            String content = Files.readString(Path.of(filePath));
            return parseMovies(content);
        } catch (IOException ex) {
            throw new MovieDataException("не удалось прочитать файл: " + filePath);
        }
    }

    private List<Movie> parseMovies(String json) throws MovieDataException {
        int moviesArrayStart = json.indexOf("[");
        int moviesArrayEnd = json.lastIndexOf("]");
        if (moviesArrayStart == -1 || moviesArrayEnd == -1 || moviesArrayStart >= moviesArrayEnd) {
            throw new MovieDataException("некорректный формат json файла");
        }

        String moviesBody = json.substring(moviesArrayStart + 1, moviesArrayEnd).trim();
        List<Movie> movies = new ArrayList<>();
        int searchFrom = 0;

        while (searchFrom < moviesBody.length()) {
            int movieStart = moviesBody.indexOf("{", searchFrom);
            if (movieStart == -1) {
                break;
            }
            int castKeyIndex = moviesBody.indexOf("\"cast\"", movieStart);
            int castEndIndex = moviesBody.indexOf("]", castKeyIndex);
            int movieEnd = moviesBody.indexOf("}", castEndIndex);
            if (castKeyIndex == -1 || castEndIndex == -1 || movieEnd == -1) {
                throw new MovieDataException("ошибка структуры объекта фильма в файле");
            }

            String movieBlock = moviesBody.substring(movieStart, movieEnd + 1);
            movies.add(parseSingleMovie(movieBlock));
            searchFrom = movieEnd + 1;
        }

        if (movies.isEmpty()) {
            throw new MovieDataException("список фильмов в файле пуст");
        }
        return movies;
    }

    private Movie parseSingleMovie(String block) throws MovieDataException {
        String name = extractStringValue(block, "\"name\"");
        int year = extractIntValue(block, "\"year\"");
        String description = extractStringValue(block, "\"description\"");

        int directorStart = block.indexOf("\"director\"");
        int directorEnd = block.indexOf("}", directorStart);
        if (directorStart == -1 || directorEnd == -1) {
            throw new MovieDataException("не найден блок режиссера");
        }
        String directorBlock = block.substring(directorStart, directorEnd + 1);
        String directorName = extractStringValue(directorBlock, "\"fullName\"");

        int castStart = block.indexOf("[");
        int castEnd = block.lastIndexOf("]");
        if (castStart == -1 || castEnd == -1) {
            throw new MovieDataException("не найден список актеров");
        }
        String castBlock = block.substring(castStart + 1, castEnd);
        List<CastMember> cast = parseCast(castBlock);

        return new Movie(name, year, description, new Director(directorName), cast);
    }

    private List<CastMember> parseCast(String castBlock) throws MovieDataException {
        List<CastMember> cast = new ArrayList<>();
        int searchFrom = 0;
        while (searchFrom < castBlock.length()) {
            int itemStart = castBlock.indexOf("{", searchFrom);
            int itemEnd = castBlock.indexOf("}", itemStart);
            if (itemStart == -1 || itemEnd == -1) {
                break;
            }
            String memberBlock = castBlock.substring(itemStart, itemEnd + 1);
            String fullName = extractStringValue(memberBlock, "\"fullName\"").strip();
            String role = extractStringValue(memberBlock, "\"role\"").strip();
            cast.add(new CastMember(fullName, role));
            searchFrom = itemEnd + 1;
        }
        return cast;
    }

    private String extractStringValue(String source, String key) throws MovieDataException {
        int keyIndex = source.indexOf(key);
        if (keyIndex == -1) {
            throw new MovieDataException("отсутствует поле " + key);
        }
        int colonIndex = source.indexOf(":", keyIndex + key.length());
        int firstQuote = source.indexOf("\"", colonIndex + 1);
        int secondQuote = source.indexOf("\"", firstQuote + 1);
        if (colonIndex == -1 || firstQuote == -1 || secondQuote == -1) {
            throw new MovieDataException("некорректное строковое значение для " + key);
        }
        return source.substring(firstQuote + 1, secondQuote);
    }

    private int extractIntValue(String source, String key) throws MovieDataException {
        int keyIndex = source.indexOf(key);
        if (keyIndex == -1) {
            throw new MovieDataException("отсутствует поле " + key);
        }
        int colonIndex = source.indexOf(":", keyIndex + key.length());
        int commaIndex = source.indexOf(",", colonIndex + 1);
        if (colonIndex == -1 || commaIndex == -1) {
            throw new MovieDataException("некорректное числовое значение для " + key);
        }
        String numberText = source.substring(colonIndex + 1, commaIndex).strip();
        try {
            return Integer.parseInt(numberText);
        } catch (NumberFormatException ex) {
            throw new MovieDataException("некорректный год выпуска: " + numberText);
        }
    }
}
