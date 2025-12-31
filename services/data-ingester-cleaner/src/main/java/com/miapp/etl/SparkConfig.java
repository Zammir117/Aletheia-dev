package com.miapp.etl;

import org.apache.spark.SparkConf;
import org.apache.spark.sql.SparkSession;

public class SparkConfig {
    public static SparkSession getSession(boolean isLocal) {
        SparkConf conf = new SparkConf().setAppName("AletheiaIngester");

        String minioUrl = System.getenv("MINIO_ENDPOINT");
        if (minioUrl == null) minioUrl = "http://localhost:9000";

        String accessKey = System.getenv("MINIO_ACCESS_KEY");
        if (accessKey == null) accessKey = "minioadmin";

        String secretKey = System.getenv("MINIO_SECRET_KEY");
        if (secretKey == null) secretKey = "minioadmin";

        conf.set("spark.hadoop.fs.s3a.endpoint", minioUrl);
        conf.set("spark.hadoop.fs.s3a.access.key", accessKey);
        conf.set("spark.hadoop.fs.s3a.secret.key", secretKey);
        conf.set("spark.hadoop.fs.s3a.path.style.access", "true"); // Obligatorio para MinIO
        conf.set("spark.hadoop.fs.s3a.impl", "org.apache.hadoop.fs.s3a.S3AFileSystem");

        // Optimización de subida (Opcional pero acelera escritura)
        conf.set("spark.hadoop.fs.s3a.connection.ssl.enabled", "false");
        conf.set("spark.hadoop.mapreduce.fileoutputcommitter.algorithm.version", "2");

        // Configuración para Prometheus - expone métricas en el puerto 4040/metrics.
        conf.set("spark.ui.prometheus.enabled", "true");
        conf.set("spark.executor.processTreeMetrics.enabled", "true");

        conf.set("spark.metrics.conf.*.sink.prometheusServlet.class", "org.apache.spark.metrics.sink.PrometheusServlet");
        conf.set("spark.metrics.conf.*.sink.prometheusServlet.path", "/metrics/prometheus");

        String masterEnv = System.getenv("SPARK_MASTER");

        if (masterEnv != null && !masterEnv.isEmpty()) {
            conf.setMaster(masterEnv);
        } else if (isLocal) {
            conf.setMaster("local[*]");
        }

        return SparkSession.builder()
                .config(conf)
                .getOrCreate();
    }
}
