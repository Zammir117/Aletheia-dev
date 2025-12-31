import sys
import time
import polars as pl
from tqdm import tqdm
from prometheus_client import start_http_server, Counter, Gauge, Summary
from config import *
from sentiment import SentimentEngine
from finance import fetch_market_data
from analytics import aggregate_daily, calculate_correlations
from db import save_metrics
from utils import download_model_if_not_exists


NEWS_PROCESSED = Counter('aletheia_news_processed_total', 'Total de noticias procesadas')
INFERENCE_TIME = Summary('aletheia_inference_seconds', 'Tiempo gastado en inferencia ONNX')
SENTIMENT_GAUGE = Gauge('aletheia_last_avg_sentiment', 'Último sentimiento promedio calculado')

def main():
    start_http_server(8000)
    print("🔭 Métricas expuestas en puerto 8000")

    download_model_if_not_exists(MODEL_PATH);
    # 1. Iniciar Engine
    print(f"Cargando modelo desde {MODEL_PATH}...")
    try:
        engine = SentimentEngine(MODEL_PATH)
    except Exception as e:
        print(f"❌ Error cargando modelo: {e}")
        sys.exit(1)

    # 2. Conectándose a MINIO para leer parquets
    print(f"Conectando al Data Lake en {MINIO_ENDPOINT}...")
    s3_path = f"s3://{BUCKET_DATA}/news/**/*.parquet"

    try:
        q = pl.scan_parquet(
            s3_path,
            storage_options=STORAGE_OPTIONS
        )

        # Validación rápida: Intentar obtener el esquema verifica la conexión
        print(f"Esquema detectado: {q.collect_schema().names()}")

    except Exception as e:
        print(f"❌ Error conectando a MinIO: {e}")
        return

    # Filtrar fechas inválidas y preparar texto
    # Estrategia: "TITULO. CUERPO(cortado)"
    df_raw = q.filter(pl.col("publishedAt").is_not_null()) \
        .with_columns([
            pl.col("publishedAt").str.slice(0, 10).str.to_date("%Y-%m-%d").alias("fecha"),
            pl.format("{} . {}",
                      pl.col("title").fill_null(""),
                      pl.col("body").fill_null("").str.slice(0, TRUNCATE_BODY)
            ).alias("texto_completo")
        ]) \
        .filter(pl.col("texto_completo").str.len_chars() > 5).collect() # Filtro final: si título y cuerpo eran nulos, adiós.

    if df_raw.height == 0:
        print("❌ No se encontraron noticias válidas.")
        return

    print(f"Procesando {df_raw.height} noticias en lotes de {BATCH_SIZE}...")

    # 3. Inferencia por Lotes (Batch Inference)
    texts = df_raw["texto_completo"].to_list()
    all_scores = []

    # Iteramos en trozos (chunks)
    for i in tqdm(range(0, len(texts), BATCH_SIZE), desc="Analizando Sentimiento"):
        batch_texts = texts[i: i + BATCH_SIZE]
        start_time = time.time()
        batch_scores = engine.predict_batch(batch_texts)  # Devuelve numpy array
        INFERENCE_TIME.observe(time.time() - start_time)
        all_scores.extend(batch_scores)
        NEWS_PROCESSED.inc(len(batch_texts))


    # 4. Unir Scores al DataFrame
    df_scored = df_raw.with_columns(pl.Series(name="sentiment", values=all_scores))

    # 5. Agregación y Finanzas
    df_daily_news = aggregate_daily(df_scored)

    # Obtener rango de fechas para descargar finanzas
    min_date = df_daily_news["fecha"].min()
    df_finance = fetch_market_data(TICKER, min_date)

    # 6. Cruce Final
    df_final = df_daily_news.join(df_finance, on="fecha", how="inner")

    if df_final.height < 5:
        print("Pocos datos coincidentes para calcular correlación.")
        print(df_final)
        return

    if df_daily_news.height > 0:
        # Tomamos el sentimiento promedio del día procesado
        avg_sentiment = df_daily_news["sentimiento_promedio"][-1]

        SENTIMENT_GAUGE.set(avg_sentiment)
        print(f"📊 Métrica enviada a Prometheus: Sentiment={avg_sentiment}")

    # 7. Análisis Estadístico
    df_analisis = calculate_correlations(df_final)

    # 8. Guardar Resultados
    save_metrics(df_analisis)
    print(f"\n✅ Resultados guardados en PostgreSQL")
    print(df_analisis.head())

    print()

    print("Esperando scraping de métricas...")
    time.sleep(120)
    print("Tiempo de espera terminado, cerrando sesión")
    # output_file = "aletheia_results.csv"
    # df_analisis.write_csv(output_file)
    # print(f"\n✅ Resultados guardados en {output_file}")
    # print(df_analisis.head())


if __name__ == "__main__":
    main()