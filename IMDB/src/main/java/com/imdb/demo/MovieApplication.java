package com.imdb.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class MovieApplication {

	public static void main(String[] args) {
		System.out.println("Main line");
		System.out.println("Someting");
		SpringApplication.run(MovieApplication.class, args);
	}

}
