package com.imdb.demo.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.imdb.demo.model.Movie;
import com.imdb.demo.model.MovieRequest;
import com.imdb.demo.service.MovieService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;



@RestController
@RequestMapping("/")
public class MovieController {

    @Autowired 
    private MovieService movieService;
    
    @GetMapping("/health")
    public String health() {
        return "this is health check";
    }

    @GetMapping("/movies")
    public ResponseEntity<List<Movie>> getMovies(@ModelAttribute("movieParams") MovieRequest movieRequest) {
        try {
            System.out.println(movieRequest.toString());
            List<Movie> movieList = movieService.searchMovies(movieRequest);
            // TODO: Add request validator and exception for bad request
            return ResponseEntity.ok(movieList);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/movies/all")
    public ResponseEntity<List<Movie>> getAllMovies() {
        try {
            List<Movie> movieList = movieService.getAllMovies();
            return ResponseEntity.ok(movieList);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/movie")
    public ResponseEntity<Movie> getMovie(@RequestParam Long id) {
        try {
            return ResponseEntity.ok(this.movieService.getMovieById(id));
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    @PostMapping("/movies")
    public ResponseEntity<Movie> addMovie(@RequestBody MovieRequest request) {
        try {
            Movie addedMovie = movieService.addMovie(request);
            return ResponseEntity.ok(addedMovie);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
}
