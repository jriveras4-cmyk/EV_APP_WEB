package com.mercado.inventario.controller;

import com.mercado.inventario.dto.*;
import com.mercado.inventario.service.ProductoService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/productos")
public class ProductoController {

    private final ProductoService service;

    public ProductoController(ProductoService service) {
        this.service = service;
    }

    // ROLE_USER (ver SecurityConfig)
    @GetMapping
    public ResponseEntity<ApiResponse<?>> listar(Pageable pageable) {
        return ResponseEntity.ok(service.listar(pageable));
    }

    // ROLE_ADMIN
    @PostMapping
    public ResponseEntity<ApiResponse<ProductoResponseDTO>> crear(@Valid @RequestBody ProductoRequestDTO dto) {
        ProductoResponseDTO creado = service.crear(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(creado, "Producto creado correctamente", null));
    }

    // ROLE_ADMIN
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Object>> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.ok(ApiResponse.ok(null, "Producto eliminado correctamente", null));
    }
}
