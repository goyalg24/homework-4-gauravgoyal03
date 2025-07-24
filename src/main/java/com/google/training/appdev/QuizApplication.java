package com.google.training.appdev;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class QuizApplication {

	public static void main(String[] args) {
		System.out.println("📦 Starting Spring Boot QuizApplication...");
		SpringApplication.run(QuizApplication.class, args);
	}
}