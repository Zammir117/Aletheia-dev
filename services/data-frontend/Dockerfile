FROM ghcr.io/astral-sh/uv:0.9.18-python3.11-trixie-slim

WORKDIR /app

# CONFIGURACIÓN DE UV
ENV UV_COMPILE_BYTECODE=1

# Instalacion de dependencias
COPY pyproject.toml uv.lock ./

# Sincronizamos el entorno.
# --frozen: Falla si el lockfile no coincide (garantía de reproducibilidad)
# --no-dev: No instala dependencias de desarrollo
# --no-install-project: Solo instala las librerías (pandas, streamlit...)
RUN uv sync --frozen --no-dev --no-install-project

# Copiar codigo fuente
COPY src/ ./src

# Agregamos el entorno virtual al PATH para poder ejecutar 'streamlit' directamente
ENV PATH="/app/.venv/bin:$PATH"

# Exponemos el puerto de Streamlit
EXPOSE 8501

# Comando de ejecución
# --server.address=0.0.0.0 es obligatorio para que sea visible desde fuera del contenedor
CMD ["streamlit", "run", "src/app.py", "--server.address=0.0.0.0"]