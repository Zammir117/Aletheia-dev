package com.miapp.etl.utils;

import org.jsoup.parser.Parser;

public class TextSanitizer {

    public static String clean(String text) {
        if (text == null || text.isEmpty()) return "";

        // 1. Reemplazar Non-Breaking Spaces (Código ASCII 160 / Unicode \u00a0)
        String cleaned = text.replace("&nbsp;", " ")
                .replace("\u00a0", " ");

        // 2. Eliminar comentarios HTML (<!-- ... -->)
        cleaned = cleaned.replaceAll("<!--.*?-->", "");

        // 3. Normalizar espacios en blanco (quita dobles espacios, tabs, saltos de línea excesivos)
        cleaned = cleaned.replaceAll("\\s+", " ").trim();

        // 4. Unescape final por si quedan cosas como &amp; o &quot;
        cleaned = Parser.unescapeEntities(cleaned, true);

        return cleaned;
    }
}
