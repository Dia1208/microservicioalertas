package com.zaror.microservicioalertas.controller;

import com.zaror.microservicioalertas.dto.PerfilUsuario;
import com.zaror.microservicioalertas.dto.PerfilRequest;
import com.zaror.microservicioalertas.dto.RecuperacionRequest;
import org.springframework.web.bind.annotation.PutMapping;
import com.zaror.microservicioalertas.dto.RegistroUsuarioRequest;
import com.zaror.microservicioalertas.service.ApiUsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final ApiUsuarioService usuarios;

    public AuthController(ApiUsuarioService usuarios) {
        this.usuarios = usuarios;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public PerfilUsuario registrar(@Valid @RequestBody RegistroUsuarioRequest solicitud) {
        return usuarios.registrarVecino(solicitud);
    }

    @PutMapping("/me")
    public PerfilUsuario editar(Authentication auth, @Valid @RequestBody PerfilRequest datos) {
        return usuarios.editar(auth.getName(), datos);
    }

    @PostMapping("/codigo")
    public java.util.Map<String, String> codigo(Authentication auth) {
        return java.util.Map.of("codigo", usuarios.generarCodigo(auth.getName()));
    }

    @PostMapping("/restablecer")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void restablecer(@Valid @RequestBody RecuperacionRequest datos) {
        usuarios.restablecer(datos);
    }

    @GetMapping("/me")
    public PerfilUsuario perfil(Authentication autenticacion) {
        return usuarios.perfil(autenticacion.getName());
    }
}
