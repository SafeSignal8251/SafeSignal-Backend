package com.upc.safesignal.Dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SugerenciaIADTO {
    @Schema(description = "Tipo de incidente sugerido (uno de los tipos del formulario de reportes)", example = "Arrebato de celular")
    private String tipo_incidente;
    @Schema(description = "Nivel de riesgo sugerido: BAJO, MEDIO o ALTO", example = "MEDIO")
    private String nivel_riesgo;
    @Schema(description = "Motivo breve de la sugerencia", example = "Robo sin violencia aparente de un objeto personal en la vía pública.")
    private String motivo;
    @Schema(description = "Quién generó la sugerencia: GEMINI (modelo de IA externo) o REGLAS (respaldo propio cuando el servicio no está disponible)", example = "GEMINI")
    private String fuente;
}
