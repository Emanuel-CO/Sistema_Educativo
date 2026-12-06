package com.sena.crud.service;

import com.sena.crud.model.producto;
import com.sena.crud.repository.ProductoRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;

    public ProductoService(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    public List<producto> listarTodos() {
        return productoRepository.findAll();
    }

    public Optional<producto> obtenerPorId(Long id) {
        return productoRepository.findById(id);
    }

    public producto guardar(producto producto) {
        return productoRepository.save(producto);
    }

    public Optional<producto> actualizar(Long id, producto datosNuevos) {
        return productoRepository.findById(id).map(productoExistente -> {
            productoExistente.setNombre(datosNuevos.getNombre());
            productoExistente.setDescripcion(datosNuevos.getDescripcion());
            productoExistente.setPrecio(datosNuevos.getPrecio());
            return productoRepository.save(productoExistente);
        });
    }

    public boolean eliminar(Long id) {
        if (productoRepository.existsById(id)) {
            productoRepository.deleteById(id);
            return true;
        }
        return false;
    }
}