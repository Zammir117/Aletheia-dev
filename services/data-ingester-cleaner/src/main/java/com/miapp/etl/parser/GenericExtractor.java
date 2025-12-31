package com.miapp.etl.parser;

import org.jsoup.nodes.Document;

import java.time.LocalDateTime;

public class GenericExtractor extends BaseExtractor {

    @Override
    public String getBody(Document doc) {
        // 1. Intentar sacar del JSON-LD (heredado de BaseExtractor)
        String jsonBody = getBodyFromJson(doc);
        if (jsonBody != null && !jsonBody.isEmpty()) return jsonBody;

        // 2. Intentar buscar contenedores semánticos estándar de HTML5
        String content = doc.select("article p, main p, .post-content p, .article-body p").text();

        // 3. Fallback extremo: Si no hay párrafos, usar la descripción de Meta
        if (content.isEmpty()) {
            content = getMeta(doc, "og:description", "twitter:description", "description");
        }

        return content;
    }

    @Override
    public String getPublishedDate(Document doc) {
        // Intentar varias metas comunes de fecha
        String date = getMeta(doc,
                "article:published_time",
                "og:pubdate",
                "pubdate",
                "date",
                "dc.date"
        );
        return date.isEmpty() ? LocalDateTime.now().toString() : date;
    }
}