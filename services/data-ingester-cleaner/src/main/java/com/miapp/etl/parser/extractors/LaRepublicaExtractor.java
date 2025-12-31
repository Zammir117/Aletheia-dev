package com.miapp.etl.parser.extractors;

import com.miapp.etl.parser.BaseExtractor;
import org.jsoup.nodes.Document;

public class LaRepublicaExtractor extends BaseExtractor {
    @Override
    public String getBody(Document doc) {
        // Intentar sacar del JSON primero (LR suele tenerlo limpio)
        String jsonBody = getBodyFromJson(doc);
        if (jsonBody != null && !jsonBody.isEmpty()) return jsonBody;

        // Opción 1: Selector conocido
        String body = doc.select("div.html-content").text();

        // Opción 2: Fallback a estructura semántica de noticia
        if (body.isEmpty()) {
            // "post-content" o simplemente buscar párrafos dentro del article
            body = doc.select("div.post-content, article.post p").text();
        }

        // Opción 3: Último recurso, texto de la noticia excluyendo sidebar/header
        if (body.isEmpty()) {
            // lead + cuerpo
            body = doc.select("div.lead, div.body-text").text();
        }

        return body;
    }
}