package com.mercado.inventario.service;

import com.mercado.inventario.dto.*;
import com.mercado.inventario.exception.ResourceNotFoundException;
import com.mercado.inventario.model.Producto;
import com.mercado.inventario.repository.ProductoRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductoService {

    private final ProductoRepository repository;

    public ProductoService(ProductoRepository repository) {
        this.repository = repository;
    }

    // Cache-aside: hit -> Redis responde sin tocar la BD; miss -> consulta BD y guarda en Redis
    @Cacheable(value = "productos", key = "#pageable.pageNumber + '-' + #pageable.pageSize + '-' + #pageable.sort.toString()")
    public ApiResponse<List<ProductoResponseDTO>> listar(Pageable pageable) {
        Page<Producto> pagina = repository.findByActivoTrue(pageable);
        List<ProductoResponseDTO> data = pagina.getContent().stream()
                .map(this::toResponse)
                .toList();
        PageMeta meta = new PageMeta(pagina.getNumber(), pagina.getSize(),
                pagina.getTotalElements(), pagina.getTotalPages());
        return ApiResponse.ok(data, "Listado obtenido correctamente", meta);
    }

    // Invalida TODO el namespace "productos" para no servir datos obsoletos tras un alta
    @CacheEvict(value = "productos", allEntries = true)
    public ProductoResponseDTO crear(ProductoRequestDTO dto) {
        Producto p = new Producto();
        p.setNombre(dto.getNombre());
        p.setCategoria(dto.getCategoria());
        p.setStock(dto.getStock());
        p.setPrecio(dto.getPrecio());
        p.setActivo(true);
        return toResponse(repository.save(p));
    }

    // Invalida TODO el namespace "productos" para no servir datos obsoletos tras una baja
    @CacheEvict(value = "productos", allEntries = true)
    public void eliminar(Long id) {
        Producto p = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No existe un producto con id " + id));
        p.setActivo(false);
        repository.save(p);
    }

    private ProductoResponseDTO toResponse(Producto p) {
        return new ProductoResponseDTO(p.getId(), p.getNombre(), p.getCategoria(),
                p.getStock(), p.getPrecio(), p.getActivo(), p.getCreadoEn());
    }
}
