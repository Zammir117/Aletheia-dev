import polars as pl
import numpy as np


def aggregate_daily(df_news):
    """Agrupa noticias por día y calcula métricas de sentimiento."""
    return df_news.group_by("fecha").agg([
        pl.col("sentiment").mean().alias("sentimiento_promedio"),
        pl.col("sentiment").min().alias("sentimiento_min"),
        pl.col("sentiment").max().alias("sentimiento_max"),
        pl.len().alias("total_noticias")
    ]).sort("fecha")


def calculate_correlations(df_merged):
    """
    Calcula correlación inmediata y con LAG (retraso).
    Hipótesis: Noticias de HOY afectan el mercado de MAÑANA (Lag=1).
    """
    # Crear columnas desfasadas
    df_lags = df_merged.with_columns([
        pl.col("variacion_diaria").shift(-1).alias("mercado_t_mas_1"),  # Mercado mañana
        pl.col("variacion_diaria").shift(-2).alias("mercado_t_mas_2")  # Mercado pasado mañana
    ])

    print("\n📊 --- Matriz de Correlaciones ---")

    # Correlación Inmediata (Hoy vs Hoy)
    corr_0 = df_lags.select(pl.corr("sentimiento_promedio", "variacion_diaria")).item()
    print(f"Impacto Inmediato (T vs T): {corr_0:.4f}")

    # Correlación Lag 1 (Noticias Hoy vs Mercado Mañana)
    corr_1 = df_lags.select(pl.corr("sentimiento_promedio", "mercado_t_mas_1")).item()
    print(f"Impacto Predicativo (T vs T+1): {corr_1:.4f}")

    # Volatilidad vs Volumen de Noticias
    # ¿Cuando hay muchas noticias, el mercado se mueve más (sea arriba o abajo)?
    # Usamos valor absoluto de la variación
    df_vol = df_lags.with_columns(pl.col("variacion_diaria").abs().alias("magnitud_movimiento"))
    corr_vol = df_vol.select(pl.corr("total_noticias", "magnitud_movimiento")).item()
    print(f"Correlación Volumen Noticias vs Volatilidad Mercado: {corr_vol:.4f}")

    return df_lags