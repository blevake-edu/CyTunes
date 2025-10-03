package com.coms309.roundtrip;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@ComponentScan(basePackages = "com.coms309.roundtrip")
public class RoundtripApplication {

	public static void main(String[] args) {
		SpringApplication.run(RoundtripApplication.class, args);
	}

}
