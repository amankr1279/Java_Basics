package com.imdb.demo.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.imdb.demo.model.Movie;
import java.util.List;
import java.util.Optional;

public interface MovieRepository extends JpaRepository<Movie, Long> {

    public Optional<Movie> findById(Long id);

    /// Indexes : Year, Title, Popularity
    List<Movie> findByYear(Integer year);

    // Title
    List<Movie> findByTitle(String title);

    List<Movie> findByTitleOrDirector(String title, String director);

    List<Movie> findByPopularity(Double popularity);

    List<Movie> findByTitleAndYear(String title, Integer year);

    List<Movie> findByYearAndPopularity(Integer year, Double popularity);

    List<Movie> findByTitleAndPopularity(String title, Double popularity);

    /// Ratings
    List<Movie> findByRatingGreaterThan(Double rating);

    List<Movie> findByRatingLessThanEqual(Double rating);

    List<Movie> findByRating(Double rating);

    List<Movie> findByRatingBetween(Double rating1, Double rating2);

    // /// Genre
    // @Query("""
    // SELECT m
    // FROM Movie m
    // WHERE EXISTS (
    //     SELECT 1
    //     FROM m.genre g
    //     WHERE LOWER(g) = LOWER(:genre)
    // )
    // """)
    // List<Movie> findMoviesByGenre(@Param("genre") String genre);

    // /// Stars
    // @Query("""
    // SELECT DISTINCT m
    // FROM Movie m
    // JOIN m.stars s
    // WHERE LOWER(s) LIKE LOWER(CONCAT('%', :star, '%'))
    // """)
    // List<Movie> findMoviesByStar(@Param("star") String star);
}