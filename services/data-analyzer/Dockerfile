# Construcción (Builder)
FROM ghcr.io/astral-sh/uv:0.9.18-python3.11-trixie-slim AS builder

WORKDIR /app
ENV UV_COMPILE_BYTECODE=1
ENV UV_LINK_MODE=copy

# Copiamos archivos de dependencias
COPY pyproject.toml uv.lock ./

# Instalamos
RUN uv sync --frozen --no-dev --no-install-project --no-editable

# ---------------------------------------------------------
# Ejecución (Runner)
FROM python:3.11-slim-trixie

WORKDIR /app

# Solo traemos el entorno virtual limpio del builder
COPY --from=builder /app/.venv /app/.venv
COPY src/ ./src

# Configuraciones finales
ENV PATH="/app/.venv/bin:$PATH"
ENV PYTHONUNBUFFERED=1

EXPOSE 8000

CMD ["python", "src/main.py"]