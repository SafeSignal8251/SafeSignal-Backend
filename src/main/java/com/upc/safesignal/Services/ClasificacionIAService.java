package com.upc.safesignal.Services;

import com.upc.safesignal.Dtos.SugerenciaIADTO;

public interface ClasificacionIAService {

    // Sugiere el tipo y el nivel de riesgo de un reporte a partir de su descripción
    SugerenciaIADTO sugerir(String descripcion);
}
