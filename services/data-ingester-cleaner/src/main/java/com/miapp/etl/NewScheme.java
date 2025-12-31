package com.miapp.etl;

import java.util.UUID;

public class NewScheme {
    public UUID newsId;
    public String source; // Medio que publico la noticia
    public String url; // Puede ser nulo
    public String title;
    public String author; // Puede ser nulo
    public String publishedAt;
    public String body;
    public String language; // Todos están en español pero se añaden
    public String ingestedAt; // Para auditar ingestas hechas

    public NewScheme(String source, String url, String title, String author, String publishedAt, String body, String language, String ingestedAt) {
        this.newsId = UUID.randomUUID();
        this.source = source;
        this.url = url;
        this.title = title;
        this.author = author;
        this.publishedAt = publishedAt;
        this.body = body;
        this.language = language;
        this.ingestedAt = ingestedAt;
    }

    public NewScheme() {
        this.newsId = UUID.randomUUID();
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getPublishedAt() {
        return publishedAt;
    }

    public void setPublishedAt(String publishedAt) {
        this.publishedAt = publishedAt;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public String getIngestedAt() {
        return ingestedAt;
    }

    public void setIngestedAt(String ingestedAt) {
        this.ingestedAt = ingestedAt;
    }
}
