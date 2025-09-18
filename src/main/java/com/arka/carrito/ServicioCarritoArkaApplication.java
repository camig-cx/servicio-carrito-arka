package com.arka.carrito;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ServicioCarritoArkaApplication {

	public static void main(String[] args) {
		SpringApplication.run(ServicioCarritoArkaApplication.class, args);
	}

}
