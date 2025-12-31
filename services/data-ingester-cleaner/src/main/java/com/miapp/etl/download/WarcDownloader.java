package com.miapp.etl.download;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import java.io.InputStream;
import java.io.IOException;
import java.io.Serializable;
import java.util.concurrent.TimeUnit;

public class WarcDownloader implements Serializable {
    private static OkHttpClient client;
    private static final String BASE_URL = "https://data.commoncrawl.org/";

    private synchronized OkHttpClient getClient() {
        if (client == null) {
            client = new OkHttpClient.Builder()
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .build();
        }
        return client;
    }

    public InputStream getStream(String filename, long offset, long length) throws IOException {
        Request request = new Request.Builder()
                .url(BASE_URL + filename)
                .addHeader("Range", "bytes=" + offset + "-" + (offset + length - 1))
                .build();

        Response response = getClient().newCall(request).execute();
        if (!response.isSuccessful()) {
            response.close();
            throw new IOException("Error al descargar: " + response.code());
        }

        // Retornamos el stream directamente del cuerpo de la respuesta
        return response.body().byteStream();
    }
}