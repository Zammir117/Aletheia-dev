package com.miapp.etl.index;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.miapp.etl.utils.SourceConfig;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class IndexGenerator {

    public static void main(String[] args) {
        CommonCrawlIndexClient client = new CommonCrawlIndexClient();

        // 1. Configuración de Medios (Nombre Fuente -> Dominio)
        Map<String, SourceConfig> configs = Map.of(
                "portafolio", new SourceConfig(
                        "portafolio.co/*",
                        ".*portafolio.co/(economia|negocios|tecnologia|emprendimiento|sostenibilidad|energia)/.+",
                        ".*outputType=amp.*"
                ),

                "valora-analitik", new SourceConfig(
                        "valoraanalitik.com/*",
                        "valoraanalitik.com/(?!noticias-|sobre-|tag|author|page)[^/]+-.*",
                        ".*(\\.xml|\\.jpg|\\.png|/feed/|/amp/).*"
                ),

                "la-republica", new SourceConfig(
                        "larepublica.co/*",
                        ".*larepublica.co/(empresas|economia|finanzas)/.+",
                        ".*(/tag/|/autor/|outputType=amp).*"
                ),

                "bloomberg-linea", new SourceConfig(
                        "bloomberglinea.com/latinoamerica/colombia/*",
                        ".*bloomberglinea.com/latinoamerica/colombia/[^/]+-.*", // Solo artículos colombianos con slug
                        null
                ),

                "el-espectador", new SourceConfig(
                        "elespectador.com/*",
                        ".*elespectador.com/(actualidad|economia|politica)/[^/]+-.*", // Debe tener un slug con guion despues de la seccion
                        ".*outputType=amp.*" // Excluir historias tipo Instagram
                )
        );


        // 2. Configuración de Snapshots
        List<String> snapshots = List.of(
                "CC-MAIN-2024-10" // Febrero/Marzo 2024
        );

        List<CdxRecord> fullManifest = new ArrayList<>();

        // 3. Ejecución (Iterar Snapshots -> Iterar Medios)
        for (String snapshot : snapshots) {
            System.out.println("--- Procesando Snapshot: " + snapshot + " ---");

            for (Map.Entry<String, SourceConfig> entry : configs.entrySet()) {
                String sourceName = entry.getKey();
                SourceConfig config = entry.getValue();

                System.out.println("Buscando coordenadas para: " + config.getDomainQuery());

                List<CdxRecord> rawRecords = client.search(snapshot, config.getDomainQuery());

                List<CdxRecord> filteredRecords = rawRecords.stream()
                        .filter(r -> config.isValid(r.url))
                        .peek(r -> r.sourceTag = sourceName)
                        .collect(Collectors.toList());

                fullManifest.addAll(filteredRecords);
                System.out.println(sourceName + ": de " + rawRecords.size() + " quedaron " + filteredRecords.size());
            }
        }

        // 4. Guardar resultado a disco
        try {
            ObjectMapper mapper = new ObjectMapper();
            File outputFile = new File("cdx_manifest.json");
            mapper.writeValue(outputFile, fullManifest);
            System.out.println("Manifiesto guardado exitosamente en: " + outputFile.getAbsolutePath());
            System.out.println("Total de registros a procesar: " + fullManifest.size());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}