package com.prediozen;

import org.springframework.boot.SpringApplication;

public class TestPrediozenApplication {

	public static void main(String[] args) {
		SpringApplication.from(PrediozenApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
