package com.miapp.etl;

import com.miapp.etl.download.WarcDownloader;
import com.miapp.etl.load.ParquetNewsRepository;
import com.miapp.etl.parser.ParserWarc;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class LocalTestParser {

    public static void main(String[] args) {
        String filename = "crawl-data/CC-MAIN-2024-10/segments/1707947476374.40/warc/CC-MAIN-20240303111005-20240303141005-00110.warc.gz";
        long offset = 940706792L;
        long length = 37127L;
        String url = "https://www.portafolio.co/economia/gobierno/pacho-santos-da-explicaciones-de-sus-criticas-a-colegas-del-gobierno-535737";
        System.out.println("Probando descarga real de Common Crawl...");

        WarcDownloader warcDownloader = new WarcDownloader();

        try {
            InputStream first = warcDownloader.getStream(filename, offset, length);
            NewScheme result = ParserWarc.parser(first, "portafolio", url);

            if (result != null) {
                System.out.println("¡Éxito!");
                System.out.println("Título: " + result.getTitle());
                System.out.println("Body length: " + result.getBody().length());
            } else {
                System.err.println("Falló el parseo.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
