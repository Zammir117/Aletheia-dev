import os
import time
import polars as pl
from sqlalchemy import create_engine
from sqlalchemy.exc import OperationalError

DB_URL = os.getenv("DATABASE_URL", "postgresql://admin:password@localhost:5432/aletheia_db")

def save_metrics(df: pl.DataFrame, table_name="daily_metrics", max_retries=5):
    """
    Guarda métricas con estrategia de reintentos ante fallos de conexión.
    """
    if df.height == 0:
        print("⚠️ No hay datos para guardar.")
        return

    print(f"Intentando guardar {df.height} registros en PostgreSQL...")

    # Preparamos el motor (lazy connection)
    engine = create_engine(DB_URL)
    df_pandas = df.to_pandas()

    for attempt in range(1, max_retries + 1):
        try:
            print(f"Intento de guardado {attempt}/{max_retries}...")

            # Intentamos escribir
            df_pandas.to_sql(table_name, engine, if_exists='replace', index=False)

            print(f"Éxito: Tabla '{table_name}' actualizada correctamente.")
            return  # Salimos de la función si tuvo éxito

        except Exception as e:
            # Capturamos error
            print(f"Fallo al guardar en intento {attempt}: {e}")

            # Si es el último intento, lanzamos el error para que el programa falle (y K8s lo reinicie)
            if attempt == max_retries:
                print("Se agotaron los reintentos. Error crítico de Base de Datos.")
                raise e

            # Backoff Exponencial: Espera 5s, 10s, 15s...
            wait_time = attempt * 5
            print(f"Esperando {wait_time} segundos antes de reintentar...")
            time.sleep(wait_time)