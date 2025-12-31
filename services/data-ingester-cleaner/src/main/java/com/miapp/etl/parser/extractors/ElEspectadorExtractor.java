package com.miapp.etl.parser.extractors;

import com.miapp.etl.parser.BaseExtractor;
import org.jsoup.nodes.Document;

public class ElEspectadorExtractor extends BaseExtractor {
    @Override
    public String getBody(Document doc) {
        // 1. Prioridad absoluta al JSON-LD (es texto íntegro)
        String jsonBody = getBodyFromJson(doc);
        if (jsonBody != null && !jsonBody.isEmpty()) return jsonBody;

        // 2. HTML muy limpio como respaldo
        return doc.select("div.Article-Content p").text();
    }
}