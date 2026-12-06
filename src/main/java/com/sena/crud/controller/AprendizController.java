package com.sena.crud.controller;

import com.sena.crud.model.Aprendiz;
import com.sena.crud.service.AprendizService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/aprendices")
@CrossOrigin(origins = "*")
public class AprendizController {

    private final AprendizService aprendizService;

    public AprendizController(AprendizService aprendizService) {
        this.aprendizService = aprendizService;
    }

    @GetMapping
    public ResponseEntity<List<Aprendiz>> listar(
            @RequestParam(required = false) String texto) {
        return ResponseEntity.ok(texto == null
                ? aprendizService.listarTodos()
                : aprendizService.buscarPorTexto(texto));
    }

    @GetMapping("/buscar")
    public ResponseEntity<List<Aprendiz>> buscar(@RequestParam String texto) {
        return ResponseEntity.ok(aprendizService.buscarPorTexto(texto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Aprendiz> obtenerPorId(@PathVariable Long id) {
        return aprendizService.obtenerPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Aprendiz> crear(@Valid @RequestBody Aprendiz aprendiz) {
        return ResponseEntity.status(HttpStatus.CREATED).body(aprendizService.guardar(aprendiz));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Aprendiz> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody Aprendiz datosNuevos) {
        return aprendizService.actualizar(id, datosNuevos)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        return aprendizService.eliminar(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}
