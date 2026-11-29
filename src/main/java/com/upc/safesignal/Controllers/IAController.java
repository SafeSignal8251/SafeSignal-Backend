package com.upc.safesignal.Controllers;

import com.upc.safesignal.Dtos.SugerenciaIADTO;
import com.upc.safesignal.Dtos.SugerenciaIARequestDTO;
import com.upc.safesignal.Services.ClasificacionIAService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Inteligencia artificial", description = "Funciones de IA: clasificación automática de reportes con Gemini y detección de anomalías en sensores.")
@RestController
@RequestMapping("/api/ia")
public class IAController {

    @Autowired
    private ClasificacionIAService clasificacionIAService;

    @Operation(summary = "Sugerir el tipo y el nivel de riesgo de un reporte con IA",
            description = "Envía la descripción del incidente a Gemini y devuelve el tipo de incidente, el nivel de riesgo (BAJO, MEDIO o ALTO) y un motivo. "
                    + "Solo se envía el texto, sin datos personales. Si el servicio no está disponible responde un clasificador propio por reglas; "
                    + "el campo fuente indica cuál respondió (GEMINI o REGLAS). Requiere estar autenticado.")
    @PostMapping("/clasificar-reporte")
    public ResponseEntity<SugerenciaIADTO> clasificarReporte(@RequestBody SugerenciaIARequestDTO peticion) {
        return ResponseEntity.ok(clasificacionIAService.sugerir(peticion.getDescripcion()));
    }
}
