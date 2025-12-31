# 🌪️ Aletheia Ingester (Spark ETL)

El motor de ingesta masiva del proyecto **Aletheia**. Este servicio utiliza **Apache Spark (Java)** para descargar, procesar y limpiar datos no estructurados provenientes de **Common Crawl** (archivos WARC).

Su objetivo es transformar la "web cruda" en un Data Lake estructurado (Parquet) listo para el análisis, aplicando filtros de calidad, limpieza de HTML (Jsoup) y normalización de fechas.

## 🚀 Funcionalidades

- **Extracción Dirigida:** Utiliza un índice CDX para descargar solo los segmentos relevantes (Targeted Download) en lugar de todo el archivo WARC.
- **Limpieza Distribuida:** Procesa HTML crudo en paralelo, eliminando ruido (scripts, estilos) y extrayendo metadatos clave.
- **Almacenamiento Eficiente:** Escribe los resultados en **MinIO** (S3) particionados por fuente y comprimidos en **Snappy Parquet**.
- **Resiliencia:** Manejo de errores de red y reintentos automáticos mediante la arquitectura de Spark.

## 📋 Prerrequisitos

- **Java JDK 21** (Requerido por Spark 3.5+).
- **Maven 3.9+**.
- Acceso a una instancia de MinIO activa.

## ⚡ Paso Previo Crítico: Generación de Índices

Antes de ejecutar el pipeline de Spark, se debe generar el "mapa de ruta" de las noticias a descargar.

1. **Ejecutar el Generador:**
   Corre la clase `com.miapp.etl.index.IndexGenerator`. Esto consulta la API de Common Crawl y genera un archivo `cdx_manifest.json`.

2. **Cargar a MinIO:**
   Sube el archivo resultante al bucket `config` en tu instancia de MinIO.
   *   Ruta esperada: `s3a://config/cdx_manifest.json`

> **Nota:** El Ingester fallará si no encuentra este archivo en el Data Lake.

## 🛠️ Construcción (Build)

El proyecto utiliza el plugin `maven-shade` para generar un **Fat Jar** (Uber Jar) que contiene todas las dependencias necesarias (Spark, Hadoop-AWS, Jsoup) para ejecutarse de forma autónoma.

```bash
mvn clean package -DskipTests
```

El artefacto resultante se generará en `target/app.jar` (o el nombre definido en tu pom).

## 🚀 Ejecución

### Opción A: Local (Standalone)
Puedes ejecutar el JAR directamente. Asegúrate de tener las variables de entorno configuradas.

```bash
java -jar target/app.jar
```

### Opción B: Docker / Kubernetes
El contenedor está diseñado para ser autónomo. Simplemente ejecuta la imagen construida.

## ⚙️ Configuración (Variables de Entorno)

El comportamiento del Ingester se controla mediante las siguientes variables:

| Variable | Descripción | Valor Ejemplo (K8s/Docker) |
|----------|-------------|-------------------|
| `MINIO_ENDPOINT` | URL del servicio MinIO (S3) | `http://minio.minio-tenant.svc.cluster.local` |
| `MINIO_ACCESS_KEY` | Usuario de acceso S3 | `minioadmin` |
| `MINIO_SECRET_KEY` | Contraseña de acceso S3 | `minioadmin` |
| `APP_LIMIT` | Limita la cantidad de registros a procesar (0 = Sin límite). Útil para pruebas rápidas. | `2000` |
| `SPARK_MASTER` | Configuración de paralelismo de Spark. | `local[4]` (Usa 4 hilos) |

> **Nota sobre `SPARK_MASTER`:** En un despliegue real en clúster, esta variable apuntaría al Spark Master (`spark://...`). Para este prototipo contenerizado, `local[N]` permite usar múltiples hilos dentro del mismo pod.