package com.mercado.inventario.controller;

import com.mercado.inventario.dto.ApiResponse;
import com.mercado.inventario.dto.LoginRequestDTO;
import com.mercado.inventario.exception.CredencialesInvalidasException;
import com.mercado.inventario.model.Usuario;
import com.mercado.inventario.repository.UsuarioRepository;
import com.mercado.inventario.security.JwtUtil;
import jakarta.validation.Valid;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthController(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/login")
    public ApiResponse<Map<String, String>> login(@Valid @RequestBody LoginRequestDTO body) {
        Usuario usuario = usuarioRepository.findByUsername(body.getUsername())
                .orElseThrow(() -> new CredencialesInvalidasException("Usuario o contrasena invalidos"));

        if (!passwordEncoder.matches(body.getPassword(), usuario.getPassword())) {
            throw new CredencialesInvalidasException("Usuario o contrasena invalidos");
        }

        String token = jwtUtil.generarToken(usuario.getUsername(), usuario.getRol());
        return ApiResponse.ok(Map.of("token", token, "rol", usuario.getRol()), "Login exitoso", null);
    }
}
