package com.aluracursos.LiterAlura;

import com.aluracursos.LiterAlura.principal.Principal;
import com.aluracursos.LiterAlura.repository.AutorRepository;
import com.aluracursos.LiterAlura.repository.LibroRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ChallengeLiterAluraApplication implements CommandLineRunner {

    @Autowired
    private LibroRepository libroRepositorio;
    @Autowired
    private AutorRepository autorRepositorio;
	public static void main(String[] args) {
		SpringApplication.run(ChallengeLiterAluraApplication.class, args);
	}

    @Override
    public void run(String... args) throws Exception {
        System.out.println("Hola mundo desde Spring, me faltaba el (repository)");
        Principal principal = new Principal(libroRepositorio, autorRepositorio);
        principal.muestraElMenu();
    }
}
