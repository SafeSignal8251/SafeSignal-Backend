package com.upc.safesignal.service;

import com.upc.safesignal.ServiceImpl.DetectorAnomalias;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DetectorAnomaliasTest {

    private final DetectorAnomalias detector = new DetectorAnomalias();

    // 20 lecturas normales del acelerómetro alrededor de 9.8 m/s2
    private List<Double> historialNormal() {
        List<Double> h = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            h.add(9.8 + (i % 2 == 0 ? 0.2 : -0.2));
        }
        return h;
    }

    @Test
    void unaLecturaNormalNoEsAnomalaConHistorial() {
        DetectorAnomalias.Resultado r = detector.evaluar("ACELEROMETRO", 9.9, historialNormal());
        assertFalse(r.anomalia());
        assertEquals("Z_SCORE", r.metodo());
        assertTrue(Math.abs(r.puntaje()) < DetectorAnomalias.UMBRAL_Z);
    }

    @Test
    void unaLecturaMuyDistintaEsAnomalaConHistorial() {
        DetectorAnomalias.Resultado r = detector.evaluar("ACELEROMETRO", 18.0, historialNormal());
        assertTrue(r.anomalia());
        assertTrue(r.puntaje() >= DetectorAnomalias.UMBRAL_Z);
    }

    @Test
    void tambienDetectaValoresBajosInusuales() {
        DetectorAnomalias.Resultado r = detector.evaluar("ACELEROMETRO", 1.0, historialNormal());
        assertTrue(r.anomalia());
        assertTrue(r.puntaje() < 0);
    }

    @Test
    void unSensorQueNoVariaNoDisparaPorUnCambioPequeno() {
        List<Double> constante = new ArrayList<>();
        for (int i = 0; i < 15; i++) {
            constante.add(50.0);
        }
        assertFalse(detector.evaluar("TEMPERATURA", 50.5, constante).anomalia());
        assertTrue(detector.evaluar("TEMPERATURA", 80.0, constante).anomalia());
    }

    @Test
    void conPocoHistorialUsaUmbralesFijosPorTipo() {
        DetectorAnomalias.Resultado golpe = detector.evaluar("acelerometro", 25.0, List.of(9.8, 9.9));
        assertTrue(golpe.anomalia());
        assertEquals("UMBRAL", golpe.metodo());
        assertNull(golpe.puntaje());
        assertFalse(detector.evaluar("ACELEROMETRO", 10.0, List.of()).anomalia());
        assertTrue(detector.evaluar("FRECUENCIA_CARDIACA", 170.0, null).anomalia());
        assertTrue(detector.evaluar("FRECUENCIA_CARDIACA", 30.0, null).anomalia());
    }

    @Test
    void unTipoDesconocidoSinHistorialNoSeMarcaComoAnomalia() {
        assertFalse(detector.evaluar("OTRO", 9999.0, List.of()).anomalia());
    }
}
