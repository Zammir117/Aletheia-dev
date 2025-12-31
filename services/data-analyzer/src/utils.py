import os
from minio import Minio


def download_model_if_not_exists(local_path, bucket="models", remote_prefix="roberta-onnx"):
    # Configuración desde variables de entorno
    client = Minio(
        os.getenv("MINIO_ENDPOINT", "localhost:9000").replace("http://", ""),
        access_key=os.getenv("MINIO_ACCESS_KEY", "minioadmin"),
        secret_key=os.getenv("MINIO_SECRET_KEY", "minioadmin"),
        secure=False
    )

    if os.path.exists(local_path) and len(os.listdir(local_path)) > 0:
        print(f"✅ Modelo encontrado en caché local: {local_path}")
        return

    print(f"⬇️ Descargando modelo desde MinIO ({bucket}/{remote_prefix})...")

    objects = client.list_objects(bucket, prefix=remote_prefix, recursive=True)

    found = False
    for obj in objects:
        found = True

        # Calcular ruta relativa correcta
        rel_path = obj.object_name.replace(remote_prefix, "").lstrip("/")
        local_file_path = os.path.join(local_path, rel_path)

        os.makedirs(os.path.dirname(local_file_path), exist_ok=True)

        client.fget_object(bucket, obj.object_name, local_file_path)
        print(f"   -> Bajado: {rel_path}")

    if not found:
        raise Exception("❌ No se encontró el modelo en MinIO. Revise haberlo subido")