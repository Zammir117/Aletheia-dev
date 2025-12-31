package com.miapp.etl.parser.extractors;

import com.miapp.etl.parser.BaseExtractor;
import org.jsoup.nodes.Document;

public class ValoraAnalitikExtractor extends BaseExtractor {
    @Override
    public String getBody(Document doc) {
        // Selectores de WordPress sucios, Jsoup .text() aplana los spans automáticamente
        String body = doc.select("div.entry-content").text();

        // Opción 2: Si falla, busca por ID común en WP
        if (body.isEmpty()) {
            body = doc.select("#content, main").text();
        }

        return body;
    }

    @Override
    public String getAuthor(Document doc) {
        // Prioridad 1: HTML Semántico (según tu análisis es más confiable aquí)
        String htmlAuthor = doc.select("span.author-name").text();
        if (!htmlAuthor.isEmpty()) return htmlAuthor;

        // Prioridad 2: JSON-LD (vía BaseExtractor)
        return super.getAuthor(doc);
    }
}