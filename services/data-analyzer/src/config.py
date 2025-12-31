import os

# Rutas
BASE_DIR = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DATA_PATH = os.path.join(BASE_DIR, "data", "raw-news")
MODEL_PATH = os.path.join(BASE_DIR, "models", "roberta-onnx")

# --- CONFIGURACIÓN MINIO (DATA LAKE) ---
MINIO_ENDPOINT = os.getenv("MINIO_ENDPOINT", "http://localhost:9000")
MINIO_ACCESS_KEY = os.getenv("MINIO_ACCESS_KEY", "minioadmin")
MINIO_SECRET_KEY = os.getenv("MINIO_SECRET_KEY", "minioadmin")
BUCKET_DATA = "raw-data"
BUCKET_MODELS = "models"

STORAGE_OPTIONS = {
    "aws_endpoint_url": MINIO_ENDPOINT,
    "aws_access_key_id": MINIO_ACCESS_KEY,
    "aws_secret_access_key": MINIO_SECRET_KEY,
    "aws_region": "us-east-1", # MinIO ignora esto, pero la librería lo pide
    "aws_allow_http": "true",  # Necesario porque no se usa HTTPS local
}

# Configuración del Analizador
BATCH_SIZE = 32      # Procesar 32 noticias de golpe
MAX_LENGTH = 512     # Límite de tokens del modelo
TRUNCATE_BODY = 800  # Caracteres del cuerpo a tomar antes de tokenizar

# Finanzas
TICKER = "ICOLCAP.CL"