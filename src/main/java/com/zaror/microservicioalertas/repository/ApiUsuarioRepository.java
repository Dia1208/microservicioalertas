package com.zaror.microservicioalertas.repository;

import com.zaror.microservicioalertas.model.ApiUsuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ApiUsuarioRepository extends JpaRepository<ApiUsuario, Long> {
    Optional<ApiUsuario> findByCorreo(String correo);
    boolean existsByCorreo(String correo);

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    Optional<ApiUsuario> findForUpdateByCorreo(String correo);
}
