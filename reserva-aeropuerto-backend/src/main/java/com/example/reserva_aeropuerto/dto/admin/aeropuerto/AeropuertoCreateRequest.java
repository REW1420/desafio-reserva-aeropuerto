// AeropuertoCreateRequest.java
package com.example.reserva_aeropuerto.dto.admin.aeropuerto;

import jakarta.validation.constraints.*;

public record AeropuertoCreateRequest(
        @NotBlank @Size(min=3,max=3) String iata,
        @NotBlank @Size(max=120) String nombre,
        @NotNull Integer idCiudad
) {}
