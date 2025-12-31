import yfinance as yf
import polars as pl
import pandas as pd

def fetch_market_data(ticker, start_date):
    print(f"📈 Descargando datos de mercado para {ticker} desde {start_date}...")

    # Descargamos los datos
    df_pandas = yf.download(ticker, start=start_date, progress=False)

    # Si las columnas son MultiIndex (tienen niveles, ej: Price, Ticker), las aplanamos.
    if isinstance(df_pandas.columns, pd.MultiIndex):
        # Nos quedamos con el nivel 0 ('Close', 'Open', etc) y descartamos el Ticker
        df_pandas.columns = df_pandas.columns.get_level_values(0)

    # Reseteamos el índice para que 'Date' se convierta en una columna normal
    df_pandas = df_pandas.reset_index()
    # -----------------------------------

    # Convertimos a Polars
    df = pl.from_pandas(df_pandas)

    # print(f"Columnas detectadas: {df.columns}")

    # Selección inteligente de columnas
    col_cierre = "Adj Close" if "Adj Close" in df.columns else "Close"

    df = df.select([
        pl.col("Date").alias("fecha"),
        pl.col(col_cierre).alias("precio_cierre"),
        # Manejo seguro de volumen (a veces no viene)
        pl.col("Volume").alias("volumen_mercado") if "Volume" in df.columns else pl.lit(0).alias("volumen_mercado")
    ]).with_columns(
        pl.col("fecha").dt.date()  # Asegurar solo fecha, sin hora
    )

    # Calculamos Variación Porcentual
    df = df.with_columns(
        pl.col("precio_cierre").pct_change().alias("variacion_diaria")
    )

    return df.drop_nulls()