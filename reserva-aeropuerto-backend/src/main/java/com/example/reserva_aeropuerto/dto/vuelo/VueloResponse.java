package com.example.reserva_aeropuerto.dto.vuelo;

import com.example.reserva_aeropuerto.entity.Vuelo;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class VueloResponse {
    private Long id;
    private String codigo;
    private LocalDateTime salida;
    private LocalDateTime llegada;
    private BigDecimal tarifaBase;
    private Integer asientosDisponibles;

    // ya formateados para la UI
    private String origenNombre;   // p.ej. "Lima — Jorge Chávez (LIM)"
    private String destinoNombre;  // p.ej. "Bogotá — El Dorado (BOG)"

    public static VueloResponse from(Vuelo v) {
        var r  = v.getRuta();
        var o  = r.getOrigen();
        var oc = o.getCiudad();
        var d  = r.getDestino();
        var dc = d.getCiudad();

        String origen = (oc != null ? oc.getNombre() + " — " : "")
                + (o.getNombre() != null ? o.getNombre() : "")
                + (o.getIata() != null ? " (" + o.getIata() + ")" : "");

        String destino = (dc != null ? dc.getNombre() + " — " : "")
                + (d.getNombre() != null ? d.getNombre() : "")
                + (d.getIata() != null ? " (" + d.getIata() + ")" : "");

        return VueloResponse.builder()
                .id(v.getId())
                .codigo(v.getCodigo())
                .salida(v.getSalida())
                .llegada(v.getLlegada())
                .tarifaBase(v.getTarifaBase())
                .asientosDisponibles(v.getAsientosDisponibles())
                .origenNombre(origen)
                .destinoNombre(destino)
                .build();
    }
}
