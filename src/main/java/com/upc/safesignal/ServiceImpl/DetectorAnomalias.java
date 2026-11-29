package com.upc.safesignal.ServiceImpl;

import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Detección de anomalías en las lecturas de los sensores (funcionalidad de inteligencia artificial propia).
 *
 * Modelo estadístico: con el historial reciente del mismo dispositivo y la misma magnitud se calcula la media y la
 * desviación estándar, y la lectura nueva se mide con el puntaje z (cuántas desviaciones se aleja de lo habitual).
 * Una lectura con |z| >= 3 se considera anómala. Mientras no hay historial suficiente se usan umbrales fijos por
 * tipo de lectura, para que la detección funcione desde la primera lectura.
 */
@Component
public class DetectorAnomalias {

    /** Cantidad mínima de lecturas previas para usar el puntaje z. */
    public static final int MIN_MUESTRAS = 10;
    /** Puntaje z desde el cual una lectura es anómala. */
    public static final double UMBRAL_Z = 3.0;

    public record Resultado(boolean anomalia, Double puntaje, String metodo) {
    }

    public Resultado evaluar(String tipoLectura, double valor, List<Double> historial) {
        if (historial != null && historial.size() >= MIN_MUESTRAS) {
            double media = historial.stream().mapToDouble(Double::doubleValue).average().orElse(valor);
            double suma = 0;
            for (double h : historial) {
                suma += (h - media) * (h - media);
            }
            double desviacion = Math.sqrt(suma / (historial.size() - 1));
            // piso para la desviación: si el sensor casi no varía, un cambio pequeño no debe disparar la alarma
            double sd = Math.max(desviacion, Math.max(1.0, Math.abs(media)) * 0.05);
            double z = (valor - media) / sd;
            return new Resultado(Math.abs(z) >= UMBRAL_Z, Math.round(z * 100.0) / 100.0, "Z_SCORE");
        }
        return porUmbral(tipoLectura, valor);
    }

    private Resultado porUmbral(String tipoLectura, double valor) {
        String tipo = tipoLectura == null ? "" : tipoLectura.trim().toUpperCase();
        boolean anomala = switch (tipo) {
            case "ACELEROMETRO" -> valor >= 20;          // golpe o caída (m/s2)
            case "VELOCIDAD" -> valor >= 30;             // velocidad anormal a pie (km/h)
            case "FRECUENCIA_CARDIACA" -> valor < 40 || valor > 150;
            case "TEMPERATURA" -> valor >= 45;
            default -> false;
        };
        return new Resultado(anomala, null, "UMBRAL");
    }
}
