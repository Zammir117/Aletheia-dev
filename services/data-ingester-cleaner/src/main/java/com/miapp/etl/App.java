package com.miapp.etl;

import com.miapp.etl.index.CdxRecord;
import com.miapp.etl.load.NewsRepository;
import com.miapp.etl.load.ParquetNewsRepository;
import org.apache.spark.api.java.function.MapPartitionsFunction;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Encoders;
import org.apache.spark.sql.SparkSession;
import org.apache.spark.sql.functions;

import java.util.ArrayList;
import java.util.List;

/**
 * Hello world!
 *
 */
public class App 
{
    public static void main( String[] args )
    {
        SparkSession spark = SparkConfig.getSession(true);
        NewsRepository repository = new ParquetNewsRepository();

        String limitEnv = System.getenv("APP_LIMIT");

        int appLimit = (limitEnv != null && !limitEnv.isEmpty()) ? Integer.parseInt(limitEnv) : 0;

        System.out.println("🚀 Iniciando Ingesta. Límite configurado: " + (appLimit > 0 ? appLimit : "SIN LÍMITE"));

        Dataset<CdxRecord> cdxDataset = spark.read()
                .json("s3a://config/cdx_manifest.json")
                .withColumnRenamed("mime", "mimeType")
                .withColumnRenamed("status", "httpStatus")
                .as(Encoders.bean(CdxRecord.class));

        if (appLimit > 0) {
            // Solo si hay límite hacemos el shuffle (rand) y limit.
            // En producción (limit=0) esto se salta, ahorrando tiempo.
            cdxDataset = cdxDataset.orderBy(functions.rand()).limit(appLimit);
        }

        cdxDataset = cdxDataset.repartition(10);

        MapPartitionsFunction<CdxRecord, NewScheme> myMapper = partition -> {
            IngestionService service = new IngestionService();
            List<NewScheme> results = new ArrayList<>();
            while (partition.hasNext()) {
                NewScheme news = service.processRecord(partition.next());
                if (news != null) results.add(news);
            }
            return results.iterator();
        };

        Dataset<NewScheme> finalNews = cdxDataset.mapPartitions(myMapper, Encoders.bean(NewScheme.class));

        repository.save(finalNews, "s3a://raw-data/news");

        try {
            System.out.println("Job finalizado. Durmiendo 2 minutos para permitir scraping de Prometheus...");
            Thread.sleep(120000); // 120 segundos
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println("Apagando contexto Spark.");

        spark.stop();
    }
}
