package com.zaror.microservicioalertas.dto;

import jakarta.validation.constraints.*;

public record PerfilRequest(
        @NotBlank @Size(min = 3, max = 100) @Pattern(regexp = "[\\p{L} ]+") String nombre,
        @NotBlank @Pattern(regexp = "9[0-9]{8}") String telefono,
        @NotBlank @Size(min = 5, max = 200) String direccion
) {
    public PerfilRequest {
        nombre = nombre == null ? null : nombre.strip();
        direccion = direccion == null ? null : direccion.strip();
    }
}
