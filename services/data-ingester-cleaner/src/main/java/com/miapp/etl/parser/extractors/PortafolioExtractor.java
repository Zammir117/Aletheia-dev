package com.miapp.etl.parser.extractors;

import com.miapp.etl.parser.BaseExtractor;
import org.jsoup.nodes.Document;

public class PortafolioExtractor extends BaseExtractor {
    @Override
    public String getBody(Document doc) {
        // 1. Intento Diseño 2024 (Actual)
        String body = doc.select("div.c-cuerpo div.paragraph").text();
        if (!body.isEmpty()) return body;

        // 2. Intento Diseño Legacy (2015-2020 aprox)
        // Busca selectores genéricos que solían usar
        body = doc.select("div.article-content p, div.contenido-articulo p, div#contenido p").text();
        if (!body.isEmpty()) return body;

        // 3. Fallback Genérico (Búsqueda desesperada)
        // Busca cualquier div que tenga mucho texto
        return doc.select("div.article-wrapper p, section.article-body p").text();
    }
}