package com.infy.grocerysync;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class GrocerySyncBackendApplication

{
	public static void main(String[] args) {
		SpringApplication.run(GrocerySyncBackendApplication.class, args);
	}

}
