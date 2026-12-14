package com.zaror.microservicioalertas.dto;

import jakarta.validation.constraints.*;

public record RecuperacionRequest(
        @NotBlank @Email String correo,
        @NotBlank @Pattern(regexp = "[A-Za-z0-9_-]{32}") String codigo,
        @NotBlank @Size(min = 8, max = 72)
        @Pattern(regexp = "(?=.*[A-Z])(?=.*[0-9])[ -~]+") String clave
) {}
