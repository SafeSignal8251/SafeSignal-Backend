package com.upc.safesignal.service;

import com.upc.safesignal.Dtos.SugerenciaIADTO;
import com.upc.safesignal.ServiceImpl.ClasificacionIAServiceImpl;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ClasificacionIAServiceImplTest {

    // Sin clave de Gemini el servicio responde con el clasificador por reglas
    private final ClasificacionIAServiceImpl servicio = new ClasificacionIAServiceImpl("", "modelo-de-prueba");

    @Test
    void sinClaveUsaElRespaldoPorReglas() {
        SugerenciaIADTO s = servicio.sugerir("Dos sujetos en moto me arrebataron el celular en el paradero");
        assertEquals("Arrebato de celular", s.getTipo_incidente());
        assertEquals("MEDIO", s.getNivel_riesgo());
        assertEquals("REGLAS", s.getFuente());
    }

    @Test
    void unaDescripcionConArmasEsRiesgoAlto() {
        SugerenciaIADTO s = servicio.sugerir("Un hombre con un arma de fuego amenazó a los pasajeros");
        assertEquals("Robo / Asalto a mano armada", s.getTipo_incidente());
        assertEquals("ALTO", s.getNivel_riesgo());
    }

    @Test
    void laPalabraAlarmaNoSeConfundeConArma() {
        SugerenciaIADTO s = servicio.sugerir("Sonó la alarma del banco pero no pasó nada");
        assertEquals("Sospecha", s.getTipo_incidente());
        assertEquals("BAJO", s.getNivel_riesgo());
    }

    @Test
    void reconoceFallasDeAlumbradoYAccidentes() {
        assertEquals("Falla de alumbrado / Vía peligrosa", servicio.sugerir("El poste está sin luz y la calle muy oscura").getTipo_incidente());
        assertEquals("Accidente vehicular", servicio.sugerir("Hubo un choque entre dos autos en la esquina").getTipo_incidente());
        assertEquals("Intento de acoso", servicio.sugerir("Un desconocido me siguió varias cuadras").getTipo_incidente());
    }

    @Test
    void laDescripcionEsObligatoriaYTieneUnLimite() {
        assertThrows(RuntimeException.class, () -> servicio.sugerir("   "));
        assertThrows(RuntimeException.class, () -> servicio.sugerir(null));
        assertThrows(RuntimeException.class, () -> servicio.sugerir("a".repeat(501)));
    }

    private Map<String, Object> respuestaDeGemini(String json) {
        return Map.of("candidates", List.of(Map.of("content", Map.of("parts", List.of(Map.of("text", json))))));
    }

    @Test
    void leeUnaRespuestaValidaDeGemini() {
        SugerenciaIADTO s = ClasificacionIAServiceImpl.interpretar(respuestaDeGemini(
                "{\"tipo_incidente\":\"Intento de acoso\",\"nivel_riesgo\":\"medio\",\"motivo\":\"Hostigamiento en la vía pública\"}"));
        assertNotNull(s);
        assertEquals("Intento de acoso", s.getTipo_incidente());
        assertEquals("MEDIO", s.getNivel_riesgo());
        assertEquals("GEMINI", s.getFuente());
    }

    @Test
    void rechazaRespuestasConValoresFueraDeLaLista() {
        assertNull(ClasificacionIAServiceImpl.interpretar(respuestaDeGemini(
                "{\"tipo_incidente\":\"Inventado\",\"nivel_riesgo\":\"MEDIO\",\"motivo\":\"x\"}")));
        assertNull(ClasificacionIAServiceImpl.interpretar(respuestaDeGemini(
                "{\"tipo_incidente\":\"Sospecha\",\"nivel_riesgo\":\"CRITICO\",\"motivo\":\"x\"}")));
    }

    @Test
    void rechazaRespuestasMalFormadas() {
        assertNull(ClasificacionIAServiceImpl.interpretar(respuestaDeGemini("esto no es json")));
        assertNull(ClasificacionIAServiceImpl.interpretar(Map.of("candidates", List.of())));
        assertNull(ClasificacionIAServiceImpl.interpretar(Map.of()));
    }
}
