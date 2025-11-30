package com.mindtrade.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableAsync
@SpringBootApplication
public class MindTradeBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(MindTradeBackendApplication.class, args);
	}

}
