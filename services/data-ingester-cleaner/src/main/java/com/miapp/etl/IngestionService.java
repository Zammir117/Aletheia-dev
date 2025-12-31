package com.miapp.etl;

import com.miapp.etl.download.WarcDownloader;
import com.miapp.etl.index.CdxRecord;
import com.miapp.etl.parser.ParserWarc;

import java.io.InputStream;

public class IngestionService {
    private final WarcDownloader downloader = new WarcDownloader();

    public NewScheme processRecord(CdxRecord cdx) {
        // 1. Extraer coordenadas
        long offset = Long.parseLong(cdx.offset);
        long length = Long.parseLong(cdx.length);

        // 2. Orquestar: Descarga -> Parser
        // try-with-resources para asegurar que el InputStream se cierre
        try (InputStream is = downloader.getStream(cdx.filename, offset, length)) {

            // Llamamos al parser
            return ParserWarc.parser(is, cdx.sourceTag, cdx.url);

        } catch (Exception e) {
            // Logs de observabilidad
            return null;
        }
    }
}
