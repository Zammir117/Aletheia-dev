import streamlit as st
import pandas as pd
import plotly.graph_objects as go
from sqlalchemy import create_engine
import os

# --- CONFIGURACIÓN ---
st.set_page_config(
    page_title="Aletheia | Market Intelligence",
    page_icon="👁️",
    layout="wide",
    initial_sidebar_state="expanded"
)

# Conexión a BD (Variable de entorno para Docker, localhost por defecto)
DB_URL = os.getenv("DATABASE_URL", "postgresql://admin:password@localhost:5432/aletheia_db")


# --- FUNCIONES ---
@st.cache_data(ttl=60)
def load_data():
    """Lee los datos de PostgreSQL y cachea por 60 segundos."""
    try:
        engine = create_engine(DB_URL)
        query = "SELECT * FROM daily_metrics ORDER BY fecha ASC"
        df = pd.read_sql(query, engine)
        # Asegurar formato fecha
        df['fecha'] = pd.to_datetime(df['fecha'])
        return df
    except Exception as e:
        st.error(f"Error conectando a la Base de Datos: {e}")
        return pd.DataFrame()


def calculate_kpis(df):
    """Calcula métricas resumen del periodo seleccionado."""
    if df.empty: return None

    latest = df.iloc[-1]
    prev = df.iloc[-2] if len(df) > 1 else latest

    # Correlación en este periodo específico
    corr = df['sentimiento_promedio'].corr(df['mercado_t_mas_1'])

    return {
        "precio": latest['precio_cierre'],
        "delta_precio": latest['precio_cierre'] - prev['precio_cierre'],
        "sentimiento": latest['sentimiento_promedio'],
        "delta_sentimiento": latest['sentimiento_promedio'] - prev['sentimiento_promedio'],
        "correlacion_periodo": corr
    }


# --- INTERFAZ PRINCIPAL ---

# 1. Sidebar (Filtros)
with st.sidebar:
    st.title("👁️ Aletheia")
    st.markdown("---")
    st.subheader("Configuración")

    df_raw = load_data()

    if not df_raw.empty:
        min_date = df_raw['fecha'].min().date()
        max_date = df_raw['fecha'].max().date()

        date_range = st.date_input(
            "Rango de Análisis",
            value=(min_date, max_date),
            min_value=min_date,
            max_value=max_date
        )
    else:
        st.warning("Esperando datos del Analyzer...")
        date_range = []

# Lógica de filtrado
if not df_raw.empty and len(date_range) == 2:
    start_date, end_date = date_range
    # Filtrar DataFrame
    mask = (df_raw['fecha'].dt.date >= start_date) & (df_raw['fecha'].dt.date <= end_date)
    df = df_raw.loc[mask]
else:
    df = df_raw

# 2. Header & KPIs
st.title("Tablero de Control Financiero")
st.markdown(f"**Fuente:** Common Crawl & Yahoo Finance | **Registros:** {len(df)}")

if not df.empty:
    kpis = calculate_kpis(df)

    col1, col2, col3, col4 = st.columns(4)

    col1.metric(
        "ICOLCAP (Cierre)",
        f"${kpis['precio']:,.0f}",
        f"{kpis['delta_precio']:.2f}"
    )
    col2.metric(
        "Sentimiento Noticias",
        f"{kpis['sentimiento']:.4f}",
        f"{kpis['delta_sentimiento']:.4f}",
        delta_color="off"  # El color depende del valor, no del delta
    )
    col3.metric(
        "Noticias Analizadas",
        f"{df['total_noticias'].sum()}"
    )

    # Color dinámico para correlación
    corr_val = kpis['correlacion_periodo']
    corr_label = "Positiva (Sigue)" if corr_val > 0 else "Negativa (Inversa)"
    col4.metric(
        "Correlación (T+1)",
        f"{corr_val:.4f}",
        corr_label
    )

    st.markdown("---")

    # 3. Gráfica Principal (Plotly Dual Axis)
    st.subheader("📉 Impacto del Sentimiento en el Mercado")

    fig = go.Figure()

    # Eje Y Izquierdo: Sentimiento (Barras o Área)
    fig.add_trace(go.Bar(
        x=df['fecha'],
        y=df['sentimiento_promedio'],
        name="Sentimiento",
        marker_color=df['sentimiento_promedio'].apply(lambda x: '#00cc96' if x >= 0 else '#ef553b'),
        opacity=0.6,
        yaxis='y'
    ))

    # Eje Y Derecho: Precio (Línea)
    fig.add_trace(go.Scatter(
        x=df['fecha'],
        y=df['precio_cierre'],
        name="ICOLCAP",
        line=dict(color='white', width=3),
        yaxis='y2'
    ))

    # Layout complejo
    fig.update_layout(
        template="plotly_dark",
        height=500,
        xaxis=dict(title="Fecha"),
        yaxis=dict(
            title="Score Sentimiento (-1 a 1)",
            range=[-1.1, 1.1],
            gridcolor='#333'
        ),
        yaxis2=dict(
            title="Precio ICOLCAP ($)",
            overlaying='y',
            side='right',
            showgrid=False
        ),
        legend=dict(orientation="h", y=1.1),
        margin=dict(l=0, r=0, t=30, b=0)
    )

    st.plotly_chart(fig, use_container_width=True)

    # 4. Sección de Datos y Estadísticas
    c1, c2 = st.columns([1, 2])

    with c1:
        st.subheader("🔍 Datos Recientes")
        # Mostrar tabla ordenada por fecha descendente
        st.dataframe(
            df[['fecha', 'sentimiento_promedio', 'precio_cierre', 'variacion_diaria']]
            .sort_values('fecha', ascending=False)
            .style.background_gradient(subset=['sentimiento_promedio'], cmap='RdYlGn'),
            height=300
        )

    with c2:
        st.subheader("📊 Distribución de Sentimiento")
        # Histograma simple
        fig_hist = go.Figure(data=[go.Histogram(
            x=df['sentimiento_promedio'],
            marker_color='#636efa',
            nbinsx=20
        )])
        fig_hist.update_layout(
            template="plotly_dark",
            height=300,
            xaxis_title="Score",
            yaxis_title="Frecuencia",
            margin=dict(l=0, r=0, t=30, b=0)
        )
        st.plotly_chart(fig_hist, use_container_width=True)

else:
    st.info("👋 ¡Bienvenido a Aletheia! Esperando ejecución del pipeline de datos...")