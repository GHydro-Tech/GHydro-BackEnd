package com.ghydrobackend.ghydro;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class GhydroApplication {

	public static void main(String[] args) {
		SpringApplication.run(GhydroApplication.class, args);
	}

}
