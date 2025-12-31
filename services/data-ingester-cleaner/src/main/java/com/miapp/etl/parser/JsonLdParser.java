package com.miapp.etl.parser;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.util.Iterator;

public class JsonLdParser {
    private static final ObjectMapper mapper = new ObjectMapper();

    private static String safelyGetText(JsonNode node, String fieldName) {
        if (node != null && node.has(fieldName)) {
            return node.get(fieldName).asText();
        }
        return null;
    }

    public static JsonNode extractNewsArticle(Document doc) {
        Elements scripts = doc.select("script[type=application/ld+json]");
        for (Element script : scripts) {
            try {
                JsonNode root = mapper.readTree(script.data());

                // Caso 1: Array en la raíz (ej. Portafolio a veces)
                if (root.isArray()) {
                    for (JsonNode node : root) {
                        if (isNewsArticle(node)) return node;
                    }
                }
                // Caso 2: Objeto con @graph (Valora Analitik)
                else if (root.has("@graph")) {
                    for (JsonNode node : root.get("@graph")) {
                        if (isNewsArticle(node)) return node;
                    }
                }
                // Caso 3: Objeto directo (Bloomberg, El Espectador)
                else if (isNewsArticle(root)) {
                    return root;
                }
            } catch (Exception ignored) { }
        }
        return null; // No se encontró NewsArticle
    }

    private static boolean isNewsArticle(JsonNode node) {
        if (!node.has("@type")) return false;
        String type = node.get("@type").asText();
        // A veces es un array de tipos o strings simples
        return type.contains("NewsArticle") || type.contains("Article") || type.contains("ReportageNewsArticle");
    }

    // Helper para extraer autores (Maneja string simple o array de objetos)
    public static String extractAuthor(JsonNode node) {
        if (node == null || !node.has("author")) return null;
        JsonNode author = node.get("author");

        if (author.isArray() && author.size() > 0) {
            return getNameFromNode(author.get(0));
        } else if (author.isObject()) {
            return getNameFromNode(author);
        }
        return null;
    }

    private static String getNameFromNode(JsonNode node) {
        if (node == null) return null;
        return safelyGetText(node, "name");
    }
}