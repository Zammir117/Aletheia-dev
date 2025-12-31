package com.miapp.etl.parser;

import com.miapp.etl.NewScheme;
import com.miapp.etl.utils.TextSanitizer;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.netpreserve.jwarc.WarcReader;
import org.netpreserve.jwarc.WarcRecord;
import org.netpreserve.jwarc.WarcResponse;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.zip.GZIPInputStream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ParserWarc {
    private static final Logger logger = LoggerFactory.getLogger(ParserWarc.class);

    public static NewScheme parser(InputStream is, String source, String url) {
        try (WarcReader reader = new WarcReader(new GZIPInputStream(is))) {
            for (WarcRecord record : reader) {
                if (record instanceof WarcResponse) {
                    WarcResponse resp = (WarcResponse) record;

                    // Verificación de estado HTTP
                    int statusCode = resp.http().status();
                    if (statusCode != 200) {
                        logger.warn("Salto por HTTP {}: URL={}", statusCode, url);
                        return null;
                    }

                    String html = new String(resp.body().stream().readAllBytes(), StandardCharsets.UTF_8);
                    Document doc = Jsoup.parse(html);

                    // Usamos la estrategia adecuada
                    ContentExtractor extractor = ExtractorFactory.getExtractor(source);
                    return schemeBuilder(doc, url, source, extractor);
                }
            }
        } catch (Exception e) {
            logger.error("Fallo crítico parseando {} [{}]: {}", source, url, e.getMessage());
        }
        return null;
    }

    private static NewScheme schemeBuilder(Document doc, String url, String source, ContentExtractor extractor) {
        NewScheme scheme = new NewScheme();
        scheme.setSource(source);
        scheme.setUrl(url);
        scheme.setTitle(extractor.getTitle(doc));
        String rawBody = extractor.getBody(doc);
        scheme.setBody(TextSanitizer.clean(rawBody));
        scheme.setAuthor(extractor.getAuthor(doc));
        scheme.setPublishedAt(extractor.getPublishedDate(doc));
        scheme.setLanguage("spa");
        scheme.setIngestedAt(LocalDateTime.now().toString());

        // Validación mínima de calidad
        if (scheme.getBody().isEmpty()) {
            logger.debug("Cuerpo vacío detectado en: {}", url);
        }

        logger.info("[PARSED_OK] Source: {} | Date: {} | TitleLen: {}",
                source, scheme.publishedAt, scheme.title.length());

        return scheme;
    }
}