package com.alura.literatura;

import com.alura.literatura.LibroRepository;
import com.alura.literatura.Principal.Principal;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class LiteraturaApplication implements CommandLineRunner {

	private final LibroRepository libroRepository;

	public LiteraturaApplication(LibroRepository libroRepository) {
		this.libroRepository = libroRepository;
	}

	public static void main(String[] args) {
		SpringApplication.run(LiteraturaApplication.class, args);
	}

	@Override
	public void run(String... args) {
		Principal principal = new Principal(libroRepository);
		principal.muestraMenu();
	}
}
