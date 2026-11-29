package com.upc.safesignal.Dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LecturaSensorDTO {
    @Schema(description = "Identificador de la lectura", example = "1")
    private Long id_lectura;
    @Schema(description = "Magnitud medida por el sensor", example = "ACELEROMETRO")
    private String tipo_lectura;
    @Schema(description = "Valor medido (obligatorio)", example = "9.8")
    private Double valor;
    @Schema(description = "Unidad de medida", example = "m/s2")
    private String unidad;
    @Schema(description = "Fecha y hora del registro. La asigna el servidor.", example = "2026-11-27T22:15:00")
    private LocalDateTime fecha_hora;
    @Schema(description = "Opcional. Si se omite, el modelo de IA decide si la lectura es anómala; true o false fuerzan el resultado. Una lectura anómala genera una alerta automática", example = "true")
    private Boolean anomalia;
    @Schema(description = "Identificador de el dispositivo IoT", example = "1")
    private Long id_dispositivo;
    @Schema(description = "Solo en la respuesta: puntaje z de la lectura cuando la detección la hizo el modelo (|z| >= 3 es anómala)", example = "4.2")
    private Double puntaje_anomalia;
    @Schema(description = "Solo en la respuesta: cómo se decidió la anomalía: Z_SCORE, UMBRAL o MANUAL (la envió el cliente)", example = "Z_SCORE")
    private String metodo_deteccion;
}
