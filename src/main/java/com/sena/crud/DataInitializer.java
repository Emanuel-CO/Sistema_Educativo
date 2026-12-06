package com.sena.crud;

import com.sena.crud.model.Aprendiz;
import com.sena.crud.model.Programa;
import com.sena.crud.repository.AprendizRepository;
import com.sena.crud.repository.ProgramaRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final ProgramaRepository programaRepository;
    private final AprendizRepository aprendizRepository;

    public DataInitializer(ProgramaRepository programaRepository, AprendizRepository aprendizRepository) {
        this.programaRepository = programaRepository;
        this.aprendizRepository = aprendizRepository;
    }

    @Override
    public void run(String... args) {
        if (programaRepository.count() == 0) {
            programaRepository.saveAll(List.of(
                    new Programa("Análisis y Desarrollo de Software", "ADSO", "Tecnólogo", 27, true),
                    new Programa("Desarrollo de Sistemas de Información", "DSI", "Tecnólogo", 24, true)
            ));
        }

        if (aprendizRepository.count() == 0) {
            aprendizRepository.saveAll(List.of(
                    new Aprendiz("1000000001", "Juan David", "Pérez López", "juan.perez@example.com",
                            "3000000001", LocalDate.of(2002, 5, 14), "Bogotá", "Activo"),
                    new Aprendiz("1000000002", "María Fernanda", "Gómez Ruiz", "maria.gomez@example.com",
                            "3000000002", LocalDate.of(2001, 8, 22), "Medellín", "Activo"),
                    new Aprendiz("1000000003", "Andrés Felipe", "Rodríguez Díaz", "andres.rodriguez@example.com",
                            "3000000003", LocalDate.of(2003, 2, 10), "Cali", "Inactivo")
            ));
        }
    }
}
