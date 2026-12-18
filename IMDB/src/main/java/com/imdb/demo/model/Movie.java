package com.imdb.demo.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity 
@Data
@Table (
    name = "movies",
    indexes = {
        @Index (name = "idx_movie_title", columnList = "title"),
        @Index (name = "idx_movie_year", columnList = "release_year"),
        @Index (name = "idx_movie_popularity", columnList = "popularity")
    }
)
@NoArgsConstructor 
@AllArgsConstructor 
@Builder  
public class Movie {
    
    @Id 
    @GeneratedValue (strategy = GenerationType.AUTO)
    private Long id;

    @NotBlank (message = "Title is required")
    @Column (nullable = false)
    private String title;

    @Min (value = 1900, message = "Movies are not older than 1900")
    @Max (value = 2030, message = "Movies cannot be release 5 years hence")
    @Column (name = "release_year")
    private Integer year;

    @DecimalMax  (value = "10.0", message = "Ratings are <= 10")
    @DecimalMin  (value = "0.0", message = "Ratings are >= 0")
    @Column (columnDefinition = "DECIMAL(3,1) DEFAULT 0.0")
    @Builder.Default
    private Double rating = 0.0;

    @DecimalMin(
        value = "0.0",
        message = "Popularity must be at least 0"
    )
    @Column(columnDefinition = "DECIMAL(10,2) DEFAULT 0.0")
    @Builder.Default
    private Double popularity = 0.0;

    @NotBlank (message = "Description is required")
    private String description;

    @NotBlank (message = "Director is required")
    private String director;

    @NotEmpty (message = "At least one genre is required")
    @Builder.Default
    private List<String> genre = new ArrayList<>();

    @Column(name = "stars")
    @NotEmpty(message = "At least one star is required")
    @Builder.Default
    private List<String> stars = new ArrayList<>();

   
}
