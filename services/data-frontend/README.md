# 👁️ Aletheia Frontend

Interfaz de usuario y Dashboard analítico del proyecto **Aletheia**. Este componente visualiza los *insights* generados por el Analyzer, permitiendo la exploración interactiva de la relación entre noticias y mercado bursátil.

## 🚀 Funcionalidades

- **Dashboard Interactivo:** Construido con **Streamlit**.
- **Visualización Avanzada:** Gráficas de doble eje (Precio vs. Sentimiento) usando **Plotly**.
- **KPIs en Tiempo Real:** Cálculo de deltas, variaciones y métricas de volumen.
- **Filtrado Temporal:** Selectores dinámicos para ajustar la ventana de análisis.
- **Conexión Directa:** Lee métricas pre-calculadas desde **PostgreSQL** (Single Source of Truth).

## 🛠️ Instalación y Ejecución Local

Gestionado con `pyproject.toml`. Se recomienda usar **uv**.

### Prerrequisitos
- Python 3.11+
- Acceso a la base de datos PostgreSQL poblada por el Analyzer.

### Opción A: Usando `uv` (Recomendado)

1. **Sincronizar entorno:**
   ```bash
   uv sync
   ```

2. **Lanzar servidor:**
   ```bash
   uv run streamlit run src/app.py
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

3. **Lanzar servidor:**
   ```bash
   streamlit run src/app.py
   ```

## ⚙️ Configuración

| Variable | Descripción | Valor por defecto |
|----------|-------------|-------------------|
| `DATABASE_URL` | String de conexión DB | `postgresql://admin:password@localhost:5432/aletheia_db` |

Accede al dashboard en: `http://localhost:8501`