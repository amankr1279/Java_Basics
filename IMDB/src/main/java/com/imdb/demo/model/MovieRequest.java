package com.imdb.demo.model;

import java.util.List;

import lombok.Data;

@Data
public class MovieRequest {
    Integer year = 0;
    String title = "";
    String description = "";
    String director = "";
    Double popularity = 0.0;
    Double rating = 0.0;
    List<String> genre;
    List<String> stars;
    Double minRating = 0.0;
    Double maxRating = 0.0;

    public MovieRequest() {
        this.normalize();
    }

    private void normalize() {
        title = title.toLowerCase();
        description = description.toLowerCase();
        director = director.toLowerCase();
        if (genre != null) {
            for (int i = 0; i < genre.size(); i++) {
                genre.set(i, genre.get(i).toLowerCase());
            }
        }
        if (stars != null) {
            for (int i = 0; i < stars.size(); i++) {
                stars.set(i, stars.get(i).toLowerCase());
            }
        }
        
    }
}
