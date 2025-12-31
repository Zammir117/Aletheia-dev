package com.miapp.etl.parser;

import com.miapp.etl.parser.extractors.*;

import java.util.HashMap;
import java.util.Map;

public class ExtractorFactory {
    public static ContentExtractor getExtractor(String source) {
        // Normalizamos el input para evitar errores de mayúsculas/espacios
        if (source == null) {
            return new GenericExtractor();
        }

        String key = source.toLowerCase().trim();

        if (key.contains("portafolio")) return new PortafolioExtractor();
        if (key.contains("valora-analitik")) return new ValoraAnalitikExtractor();
        if (key.contains("la-republica") || key.contains("la-república")) return new LaRepublicaExtractor();
        if (key.contains("bloomberg-linea")) return new BloombergExtractor();
        if (key.contains("el-espectador")) return new ElEspectadorExtractor();

        return new GenericExtractor(); // Un fallback que solo usa Meta tags y <article> genérico
    }
}