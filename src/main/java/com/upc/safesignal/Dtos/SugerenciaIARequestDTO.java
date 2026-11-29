package com.upc.safesignal.Dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SugerenciaIARequestDTO {
    @Schema(description = "Descripción del incidente escrita por el usuario (obligatoria, máximo 500 caracteres). No incluyas datos personales",
            example = "Dos sujetos en moto me arrebataron el celular en el paradero de la avenida Universitaria.")
    private String descripcion;
}
