package com.miapp.etl.parser;

import org.jsoup.nodes.Document;

public interface ContentExtractor {
    String getTitle(Document doc);
    String getBody (Document doc);
    String getAuthor (Document doc);
    String getPublishedDate(Document doc);
}
