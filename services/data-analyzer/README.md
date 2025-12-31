# 🧠 Aletheia Analyzer

Microservicio encargado del procesamiento intensivo de datos del proyecto **Aletheia**. Este módulo consume datos crudos (Parquet) desde el Data Lake, descarga información financiera y ejecuta modelos de NLP para hallar correlaciones de mercado.

## 🚀 Funcionalidades

- **Lectura Distribuida:** Consume archivos Parquet desde MinIO (S3 compatible) usando **Polars**.
- **Inferencia de IA Optimizada:** Utiliza un modelo **RoBERTa** cuantizado en formato **ONNX** para análisis de sentimiento de alta velocidad en CPU.
- **Enriquecimiento Financiero:** Descarga y normaliza datos bursátiles (ICOLCAP) vía `yfinance`.
- **Analytics:** Calcula correlaciones estadísticas (Pearson) y métricas de Lag (T+1).
- **Persistencia:** Guarda los resultados agregados en **PostgreSQL**.

## 🛠️ Instalación y Ejecución Local

El proyecto utiliza **[uv](https://github.com/astral-sh/uv)** para una gestión de dependencias ultrarrápida y determinista, pero es compatible con `pip` gracias al estándar `pyproject.toml`.

### Prerrequisitos
- Python 3.11+
- Acceso a una instancia de MinIO y PostgreSQL (o usar el `docker-compose.yml` de infraestructura).

### Opción A: Usando `uv` (Recomendado)

1. **Sincronizar entorno:**
   Crea el entorno virtual e instala las dependencias bloqueadas.
   ```bash
   uv sync
   ```

2. **Ejecutar:**
   ```bash
   uv run src/main.py
   ```

### Opción B: Usando `pip` (Estándar)

1. **Crear entorno virtual:**
   ```bash
   python -m venv .venv
   source .venv/bin/activate  # En Windows: .venv\Scripts\activate
   ```

2. **Instalar dependencias:**
   ```bash
   pip install .
   ```

3. **Ejecutar:**
   ```bash
   python src/main.py
   ```

## ⚙️ Configuración

El servicio se configura mediante variables de entorno (o archivo `.env`):

| Variable | Descripción | Valor por defecto |
|----------|-------------|-------------------|
| `MINIO_ENDPOINT` | URL del Data Lake | `http://localhost:9000` |
| `MINIO_ACCESS_KEY` | Usuario MinIO | `minioadmin` |
| `MINIO_SECRET_KEY` | Contraseña MinIO | `minioadmin` |
| `DATABASE_URL` | String de conexión DB | `postgresql://admin:password@localhost:5432/aletheia_db` |