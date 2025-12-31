package com.miapp.etl.index;

import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import java.io.BufferedReader;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class CommonCrawlIndexClient {

    private final OkHttpClient client;
    private final ObjectMapper mapper;

    // URL base del índice
    private static final String INDEX_BASE_URL = "https://index.commoncrawl.org/";

    public CommonCrawlIndexClient() {
        this.client = new OkHttpClient.Builder()
                .connectTimeout(60, TimeUnit.SECONDS) // El API a veces es lento
                .readTimeout(60, TimeUnit.SECONDS)
                .build();
        this.mapper = new ObjectMapper();
    }

    /**
     * @param indexId El ID del snapshot, ej: "CC-MAIN-2024-10"
     * @param domain  El dominio a buscar, ej: "elespectador.com/*"
     * @return Lista de registros encontrados
     */
    public List<CdxRecord> search(String indexId, String domain) {
        List<CdxRecord> results = new ArrayList<>();

        try {
            // Construcción de la URL de consulta
            // filtro status:200 para traer solo páginas exitosas
            // output=json para parsear fácil
            String encodedUrl = URLEncoder.encode(domain, StandardCharsets.UTF_8.toString());
            String queryUrl = String.format("%s%s-index?url=%s&output=json&filter=status:200",
                    INDEX_BASE_URL, indexId, encodedUrl);

            Request request = new Request.Builder().url(queryUrl).build();

            System.out.println("Consultando Index: " + queryUrl);

            try (Response response = client.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    System.err.println("Fallo en consulta: " + response.code());
                    return results;
                }

                // Leer el stream línea por línea (JSON Lines)
                BufferedReader reader = new BufferedReader(response.body().charStream());
                String line;
                while ((line = reader.readLine()) != null) {
                    try {
                        CdxRecord record = mapper.readValue(line, CdxRecord.class);
                        // Filtro adicional: Solo queremos HTML, no imágenes ni PDFs
                        if (record.mimeType != null && record.mimeType.contains("text/html")) {
                            results.add(record);
                        }
                    } catch (Exception e) {
                        System.err.println("Error parseando línea JSON: " + e.getMessage());
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return results;
    }
}