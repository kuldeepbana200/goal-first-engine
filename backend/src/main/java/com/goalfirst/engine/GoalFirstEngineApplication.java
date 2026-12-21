package com.goalfirst.engine;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.time.Clock;
import java.time.ZoneId;

@SpringBootApplication
public class GoalFirstEngineApplication {

	public static void main(String[] args) {
		SpringApplication.run(GoalFirstEngineApplication.class, args);
	}

	@Bean
	Clock clock() {
		return Clock.system(ZoneId.of("Asia/Kolkata"));
	}

}
