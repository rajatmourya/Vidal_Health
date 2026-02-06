package com.rajat.vidal;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import com.rajat.vidal.service.WabhookService;


@SpringBootApplication
public class RajatMouryaVidalTestApplication {

	public static void main(String[] args) {
		SpringApplication.run(RajatMouryaVidalTestApplication.class, args);
	}
	
	
	@Bean
	CommandLineRunner run(WabhookService service) {
		return args -> { service.runonStartup(); };
	}

}
