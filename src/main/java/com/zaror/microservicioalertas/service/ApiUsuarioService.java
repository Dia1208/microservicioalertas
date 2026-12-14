package com.zaror.microservicioalertas.service;

import com.zaror.microservicioalertas.dto.PerfilUsuario;
import com.zaror.microservicioalertas.dto.RegistroUsuarioRequest;
import com.zaror.microservicioalertas.model.ApiUsuario;
import com.zaror.microservicioalertas.repository.ApiUsuarioRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;
import java.security.SecureRandom;
import java.util.Base64;
import com.zaror.microservicioalertas.dto.PerfilRequest;
import com.zaror.microservicioalertas.dto.RecuperacionRequest;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ApiUsuarioService implements UserDetailsService {
    private final ApiUsuarioRepository usuarios;
    private final PasswordEncoder encoder;

    public ApiUsuarioService(ApiUsuarioRepository usuarios, PasswordEncoder encoder) {
        this.usuarios = usuarios;
        this.encoder = encoder;
    }

    public PerfilUsuario registrarVecino(RegistroUsuarioRequest solicitud) {
        String correo = normalizar(solicitud.correo());
        if (usuarios.existsByCorreo(correo)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo ya está registrado");
        }
        ApiUsuario usuario = new ApiUsuario();
        usuario.setCorreo(correo);
        usuario.setClaveHash(encoder.encode(solicitud.clave()));
        usuario.setRol("VECINO");
        usuario.setNombre(solicitud.nombre());
        usuario.setTelefono(solicitud.telefono());
        usuario.setDireccion(solicitud.direccion());
        try {
            usuarios.saveAndFlush(usuario);
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo ya está registrado");
        }
        return new PerfilUsuario(correo, usuario.getRol(), usuario.getNombre(),
                usuario.getTelefono(), usuario.getDireccion());
    }

    public PerfilUsuario perfil(String correo) {
        ApiUsuario usuario = usuarios.findByCorreo(normalizar(correo))
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
        return new PerfilUsuario(usuario.getCorreo(), usuario.getRol(), usuario.getNombre(),
                usuario.getTelefono(), usuario.getDireccion());
    }

    @Transactional
    public PerfilUsuario editar(String correo, PerfilRequest datos) {
        ApiUsuario usuario = usuarios.findForUpdateByCorreo(normalizar(correo)).orElseThrow();
        usuario.setNombre(datos.nombre());
        usuario.setTelefono(datos.telefono());
        usuario.setDireccion(datos.direccion());
        return perfil(correo);
    }

    @Transactional
    public String generarCodigo(String correo) {
        ApiUsuario usuario = usuarios.findForUpdateByCorreo(normalizar(correo)).orElseThrow();
        byte[] bytes = new byte[24];
        new SecureRandom().nextBytes(bytes);
        String codigo = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        usuario.setCodigoHash(encoder.encode(codigo));
        return codigo;
    }

    @Transactional
    public void restablecer(RecuperacionRequest datos) {
        var error = new ResponseStatusException(HttpStatus.BAD_REQUEST, "Código inválido");
        ApiUsuario usuario = usuarios.findForUpdateByCorreo(normalizar(datos.correo()))
                .orElseThrow(() -> error);
        if (usuario.getCodigoHash() == null || !encoder.matches(datos.codigo(), usuario.getCodigoHash())) {
            throw error;
        }
        usuario.setClaveHash(encoder.encode(datos.clave()));
        usuario.setCodigoHash(null);
    }

    @Override
    public UserDetails loadUserByUsername(String correo) throws UsernameNotFoundException {
        ApiUsuario usuario = usuarios.findByCorreo(normalizar(correo))
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
        return User.withUsername(usuario.getCorreo())
                .password(usuario.getClaveHash())
                .roles(usuario.getRol())
                .build();
    }

    public static String normalizar(String correo) {
        return correo.trim().toLowerCase(Locale.ROOT);
    }
}
