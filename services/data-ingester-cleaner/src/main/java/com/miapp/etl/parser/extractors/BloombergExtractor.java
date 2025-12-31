package com.miapp.etl.parser.extractors;

import com.miapp.etl.parser.BaseExtractor;
import org.jsoup.nodes.Document;

public class BloombergExtractor extends BaseExtractor {
    @Override
    public String getBody(Document doc) {
        // 1. Intentar JSON-LD (Texto plano limpio)
        String jsonBody = getBodyFromJson(doc);
        if (jsonBody != null && !jsonBody.isEmpty()) return jsonBody;

        // 2. Fallback HTML (eliminando etiquetas internas si se requiere texto plano)
        // Usamos text() de Jsoup que elimina <a> y <b> dejando solo el contenido
        return doc.select("article p.body-paragraph").text();
    }
}