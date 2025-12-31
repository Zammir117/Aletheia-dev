package com.miapp.etl.parser;

import com.fasterxml.jackson.databind.JsonNode;
import com.miapp.etl.utils.DateNormalizer;
import org.jsoup.nodes.Document;

public abstract class BaseExtractor implements ContentExtractor {
    protected String getMeta(Document doc, String... selectors) {
        for (String s : selectors) {
            // Busca por 'property' (OpenGraph) o por 'name' (Standard/Twitter)
            String content = doc.select("meta[property=" + s + "]").attr("content");
            if (content.isEmpty()) {
                content = doc.select("meta[name=" + s + "]").attr("content");
            }
            if (!content.isEmpty()) return content;
        }
        return "";
    }

    @Override
    public String getTitle(Document doc) {
        JsonNode json = JsonLdParser.extractNewsArticle(doc);
        if (json != null && json.has("headline")) {
            return json.get("headline").asText();
        }
        // Fallback HTML
        String h1 = doc.select("h1").text();
        return h1.isEmpty() ? doc.title() : h1;
    }

    @Override
    public String getPublishedDate(Document doc) {
        String rawDate = "";

        // 1. Intentar desde JSON-LD
        JsonNode json = JsonLdParser.extractNewsArticle(doc);
        if (json != null && json.has("datePublished")) {
            rawDate = json.get("datePublished").asText();
        }

        // 2. Fallback a HTML si el JSON falló o estaba vacío
        if (rawDate.isEmpty()) {
            rawDate = doc.select("time").attr("datetime");
        }

        if (rawDate.isEmpty()) {
            rawDate = getMeta(doc, "article:published_time", "og:pubdate");
        }

        // 3. ESTANDARIZACIÓN
        return DateNormalizer.normalize(rawDate);
    }

    @Override
    public String getAuthor(Document doc) {
        JsonNode json = JsonLdParser.extractNewsArticle(doc);
        String author = JsonLdParser.extractAuthor(json);
        if (author != null && !author.isEmpty()) return author;

        // Fallback Meta
        String metaAuthor = doc.select("meta[name=author], meta[property=article:author]").attr("content");
        return metaAuthor.isEmpty() ? "Redacción" : metaAuthor;
    }

    // El body siempre es abstracto o específico, pero podemos intentar sacarlo del JSON si existe
    protected String getBodyFromJson(Document doc) {
        JsonNode json = JsonLdParser.extractNewsArticle(doc);
        if (json != null && json.has("articleBody")) {
            return json.get("articleBody").asText();
        }
        return null;
    }
}