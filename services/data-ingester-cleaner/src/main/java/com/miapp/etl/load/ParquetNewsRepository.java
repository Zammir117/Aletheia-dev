package com.miapp.etl.load;

import com.miapp.etl.NewScheme;
import org.apache.spark.sql.Dataset;

public class ParquetNewsRepository implements NewsRepository {
    @Override
    public void save(Dataset<NewScheme> data, String path) {
        // Validar que haya datos antes de intentar escribir (evita archivos vacíos)
        if (data.isEmpty()) {
            System.out.println("No hay datos para guardar en MinIO.");
            return;
        }

        // path vendrá desde el Main, ej: "s3a://raw-data/news"
        System.out.println("Escribiendo en Data Lake: " + path);

        data.write()
                .mode("append")
                .partitionBy("source") // Particionado físico en MinIO
                .parquet(path);

        System.out.println("Escritura finalizada.");
    }
}
