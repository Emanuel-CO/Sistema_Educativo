package com.sena.crud.service;

import com.sena.crud.model.Programa;
import com.sena.crud.repository.ProgramaRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ProgramaService {

    private final ProgramaRepository programaRepository;

    public ProgramaService(ProgramaRepository programaRepository) {
        this.programaRepository = programaRepository;
    }

    public List<Programa> listarTodos() {
        return programaRepository.findAll();
    }

    public Optional<Programa> obtenerPorId(Long id) {
        return programaRepository.findById(id);
    }

    public Programa guardar(Programa programa) {
        return programaRepository.save(programa);
    }

    public Optional<Programa> actualizar(Long id, Programa datosNuevos) {
        return programaRepository.findById(id).map(programaExistente -> {
            programaExistente.setNombre(datosNuevos.getNombre());
            programaExistente.setCodigo(datosNuevos.getCodigo());
            programaExistente.setNivel(datosNuevos.getNivel());
            programaExistente.setDuracion(datosNuevos.getDuracion());
            programaExistente.setEstado(datosNuevos.getEstado());
            return programaRepository.save(programaExistente);
        });
    }

    public boolean eliminar(Long id) {
        if (!programaRepository.existsById(id)) {
            return false;
        }
        programaRepository.deleteById(id);
        return true;
    }
}
