package com.imdb.demo.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import com.imdb.demo.model.Movie;
import com.imdb.demo.model.MovieRequest;
import com.imdb.demo.repo.MovieRepository;

@Component
@Service
public class MovieService {

    @Autowired 
    private MovieRepository movieRepository;

    public Movie getMovieById(Long id) {
        return this.movieRepository.findById(id).get();
    }

    public List<Movie> getMovies() {
        return null;
    }

    public Movie addMovie(MovieRequest request) {
        Movie movie = new Movie();

        movie.setDirector(request.getDirector());
        movie.setDescription(request.getDescription());
        movie.setTitle(request.getTitle());
        movie.setYear(request.getYear());

        System.out.println(request.toString());
        if (request.getPopularity() != null) {
            movie.setPopularity(request.getPopularity());
        }

        if (request.getRating() != null) {
            movie.setRating(request.getRating());
        }

        if (request.getGenre() != null) {
            movie.setGenre(request.getGenre());
        }

        if (request.getStars() != null) {
            movie.setStars(request.getStars());
        }

        this.movieRepository.save(movie);
        return movie;
    }

    public List<Movie> getAllMovies() {
        return this.movieRepository.findAll();
    }

    public List<Movie> searchMovies(MovieRequest request) {
        List<Movie> movies = new ArrayList<>();
        // Index vars
        String title = request.getTitle();
        Integer year = request.getYear();
        Double popularity = request.getPopularity();

        if (!title.isBlank()) {
            if (year > 0) {
                movies = movieRepository.findByTitleAndYear(title, year);
            } else if (popularity > 0.0) {
                movies = movieRepository.findByTitleAndPopularity(title, popularity);
            } else {
                movies = movieRepository.findByTitle(title);
            }
        } else if (year > 0) {
            if (popularity > 0.0) {
                movies = movieRepository.findByYearAndPopularity(year, popularity);
            } else {
                movies = movieRepository.findByYear(year);
            }
        } else if (popularity > 0.0) {
            movies = movieRepository.findByPopularity(popularity);
        } 

        // Rating, Genre and Stars filters
        movies = ratingFilter(movies, request.getMinRating(), request.getMaxRating(), request.getRating());
        // movies = genreFilter(movies, request.getGenre());
        // movies = genreFilter(movies, request.getGenre());

        return movies;
    }

    private List<Movie> ratingFilter(List<Movie> movies, Double minRating, Double maxRating, Double rating) {
        List<Movie> filtered = new ArrayList<>();
        if (minRating > 0.0 && maxRating == 0.0) {
            filtered = ratingFilterMin(movies, minRating);
            return filtered;
        } else if (minRating == 0.0 && maxRating > 0.0) {
            movies = ratingFilterMax(movies, maxRating);
            return filtered;
        } else if (minRating == 0.0 && maxRating == 0.0) {
            filtered = ratingFilterExact(movies, rating);
            return filtered;
        }
        
        if (movies.isEmpty()) {
            filtered = movieRepository.findByRatingBetween(minRating, maxRating);
        } else {
            filtered = movies.stream()
                .filter(Movie -> Movie.getRating() >= minRating && Movie.getRating() <= maxRating)
                .toList();
        }
        return filtered;
    }

    private List<Movie> ratingFilterExact(List<Movie> movies, Double rating) {
        List<Movie> filtered = new ArrayList<>();
        if (rating == 0.0) {
            return movies;
        }
        
        if (movies.isEmpty()) {
            filtered = movieRepository.findByRating(rating);
        } else {
            filtered = movies.stream()
                .filter(Movie -> Movie.getRating() == rating)
                .toList();
        }
        return filtered;
    }

    private List<Movie> ratingFilterMin(List<Movie> movies, Double rating) {
        List<Movie> filtered = new ArrayList<>();
        if (rating == 0.0) {
            return movies;
        }
        
        if (movies.isEmpty()) {
            filtered = movieRepository.findByRatingGreaterThan(rating);
        } else {
            filtered = movies.stream()
                .filter(Movie -> Movie.getRating() >= rating)
                .toList();
        }
        return filtered;
    }

    private List<Movie> ratingFilterMax(List<Movie> movies, Double rating) {
        List<Movie> filtered = new ArrayList<>();
        if (rating == 0.0) {
            return movies;
        }
        
        if (movies.isEmpty()) {
            filtered = movieRepository.findByRatingLessThanEqual(rating);
        } else {
            filtered = movies.stream()
                .filter(Movie -> Movie.getRating() <= rating)
                .toList();
        }
        return filtered;
    }

    // private List<Movie> genreFilter(List<Movie> movies, String genre) {
    //     List<Movie> filtered = new ArrayList<>();
    //     if (movies.isEmpty()) {
    //         filtered = movieRepository.findMoviesByGenre(genre);
    //     } else {
    //         filtered = movies.stream()
    //             .filter(Movie -> Movie.getGenre().contains(genre))
    //             .toList();
    //     }
    //     return filtered;
    // }

    // private List<Movie> starsFilter(List<Movie> movies, String star) {
    //     List<Movie> filtered = new ArrayList<>();
    //     if (movies.isEmpty()) {
    //         filtered = movieRepository.findMoviesByStar(star);
    //     } else {
    //         filtered = movies.stream()
    //             .filter(Movie -> Movie.getStars().contains(star))
    //             .toList();
    //     }
    //     return filtered;
    // }

}
