# 👁️ Aletheia: Distema distribuido de analisis de sentimientos

> **Aletheia (ἀλήθεια)**: Concepto filosófico griego que significa "verdad" o "desocultamiento". En este proyecto, representa el esfuerzo por revelar la correlación oculta entre la narrativa de los medios de comunicación y la realidad de los mercados financieros.

**Aletheia** es un sistema distribuido y escalable diseñado para ingerir, procesar y analizar grandes volúmenes de datos históricos de la web (Common Crawl). Utiliza una arquitectura desacoplada sobre **Kubernetes** para correlacionar el sentimiento de noticias económicas con el índice bursátil colombiano (ICOLCAP).

## 📂 Estructura del Repositorio de Infraestructura

```text
├── infra
│   ├── Aletheia Dashboard Copy-1767052367176.json  # Dashboard de Grafana exportado
│   ├── helm
│   │   └── postgres-values.yaml                    # Configuración personalizada de BD
│   └── k8s
│       ├── analyzer-job.yaml                       # Job de Análisis (Python)
│       ├── data-services
│       │   ├── minio-creds.yaml                    # Secretos para MinIO
│       │   └── minio-tenant.yaml                   # Definición del Cluster MinIO
│       ├── frontend.yaml                           # Despliegue del Dashboard Web
│       ├── ingester-job.yaml                       # Job de Ingesta (Spark)
│       ├── namespaces
│       │   ├── infraestructure-namespace.yaml
│       │   ├── minio-namespace.yaml
│       │   ├── monitoring-namespace.yaml
│       │   └── processing-namespace.yaml
│       └── observability.yaml                      # ServiceMonitors para Prometheus
```

---

## 🛠️ Guía de Despliegue (Paso a Paso)

Sigue estos pasos secuenciales para levantar la infraestructura completa en un entorno local.

### 1. Prerrequisitos

Asegúrate de tener instaladas las siguientes herramientas:
- **Minikube** (Cluster K8s local)
- **Docker** & **Docker Compose**
- **Helm** (Gestor de paquetes K8s)
- **Kustomize** (Gestión de manifiestos nativa)
- **Java 21 / Maven** (Para compilar el Ingester)
- **Python 3.11 / uv** (Para entorno local del Analyzer/Frontend)

### 2. Preparación del Cluster

Inicia Minikube y crea la segregación de espacios de nombres (Namespaces):

```bash
minikube start --memory=8192 --cpus=4

# Aplicar todos los namespaces
kubectl apply -f infra/k8s/namespaces/
```

### 3. Capa de Persistencia (Base de Datos)

Desplegamos PostgreSQL utilizando Helm con una configuración personalizada para volúmenes y credenciales.

```bash
helm install aletheia-db oci://registry-1.docker.io/bitnamicharts/postgresql \
  -f infra/helm/postgres-values.yaml \
  --namespace data-infra
```

**Acceso Administrativo (PgAdmin):**
Si deseas inspeccionar la base de datos visualmente:

1.  Exponer el puerto del servicio PostgreSQL:
    ```bash
    kubectl port-forward --namespace data-infra svc/aletheia-db-postgresql 5432:5432
    ```
2.  Lanzar PgAdmin en Docker (conectado a la red del host):
    ```bash
    docker run --rm \
      --network host \
      -e PGADMIN_DEFAULT_EMAIL=admin@admin.com \
      -e PGADMIN_DEFAULT_PASSWORD=pg123 \
      -e PGADMIN_LISTEN_PORT=5050 \
      dpage/pgadmin4
    ```
3.  Ingresar a `http://127.0.0.1:5050`.
    *   **Host:** `127.0.0.1` (gracias al port-forward)
    *   **User:** `admin`
    *   **Password:** `password` (o la definida en values.yaml)

### 4. Capa de Almacenamiento (Data Lake)

Desplegamos **MinIO** utilizando el Operador Oficial de Kubernetes para una gestión robusta.

1.  **Instalar el Operador:**
    ```bash
    kubectl kustomize github.com/minio/operator\?ref=v7.1.1 | kubectl apply -f -
    ```
    *(Verificar que el pod del operador esté corriendo en el namespace `minio-operator`)*.

2.  **Desplegar el Tenant (Instancia de MinIO):**
    ```bash
    # Credenciales
    kubectl apply -f infra/k8s/data-services/minio-creds.yaml
    # Configuración del Tenant (Sin TLS para compatibilidad con Spark)
    kubectl apply -f infra/k8s/data-services/minio-tenant.yaml
    ```

3.  **Acceso a la Consola MinIO:**
    ```bash
    kubectl port-forward svc/aletheia-lake-console -n minio-tenant 9090:9090
    ```
    Ingresa a `http://localhost:9090` (User/Pass: `minioadmin`). **Importante:** Crea los buckets `raw-data`, `config` y `models` aquí.

### 5. Capa de Observabilidad

Implementamos el stack completo de monitoreo.

1.  **Instalar Kube-Prometheus Stack:**
    ```bash
    helm repo add prometheus-community https://prometheus-community.github.io/helm-charts
    helm repo update
    helm install monitoring prometheus-community/kube-prometheus-stack -n monitoring
    ```

2.  **Configurar Monitores:**
    Aplica los ServiceMonitors para que Prometheus "vea" nuestros Jobs de Spark y Python.
    ```bash
    kubectl apply -f infra/k8s/observability.yaml
    ```

3.  **Acceso a Grafana:**
    ```bash
    kubectl port-forward svc/monitoring-grafana -n monitoring 3000:80
    ```
    *   URL: `http://localhost:3000` (User: `admin`, Pass: `prom-operator`).
    *   **Acción:** Ve a Dashboards -> Import -> Carga el archivo `infra/Aletheia Dashboard....json`.

---

## 🚀 Despliegue de Aplicaciones (CI/CD Local)

### 1. Construcción de Imágenes
Para que Kubernetes vea las imágenes sin subirlas a un registro en la nube, construimos directamente dentro del Docker Daemon de Minikube.

```bash
# Apuntar al daemon de Minikube
eval $(minikube docker-env)

# Construir imágenes (desde la raíz del proyecto)
docker build -t aletheia-ingester:local ./services/data-ingester-cleaner
docker build -t aletheia-analyzer:local ./services/data-analyzer
docker build -t aletheia-frontend:local ./services/data-frontend

# Salir del contexto de Minikube
eval $(minikube docker-env -u)
```

### 2. Carga de Artefactos (Configuración)
Antes de lanzar los Jobs, debemos subir los archivos necesarios a MinIO (`localhost:9090`).

1.  **Modelo de IA:**
    Exportar modelo a ONNX y subir la carpeta `roberta-onnx/` al bucket `models`.
    ```bash
    optimum-cli export onnx --model UMUTeam/roberta-spanish-sentiment-analysis --task text-classification roberta-onnx/
    ```
2.  **Índice de Ingesta:**
    Ejecutar el `IndexGenerator` (Java local) y subir el `cdx_manifest.json` resultante al bucket `config`.

### 3. Ejecución del Pipeline

El orden de ejecución es estricto para garantizar la dependencia de datos.

1.  **Frontend (Servicio Continuo):**
    ```bash
    kubectl apply -f infra/k8s/frontend.yaml
    ```
    *Acceso:* `minikube service frontend-service -n app-processing`

2.  **Ingester (ETL Batch):**
    Descarga y limpia los datos.
    ```bash
    kubectl apply -f infra/k8s/ingester-job.yaml
    ```

3.  **Analyzer (Inferencia Batch):**
    Procesa sentimientos y correlaciones (ejecutar cuando el Ingester termine).
    ```bash
    kubectl apply -f infra/k8s/analyzer-job.yaml
    ```

**Monitoreo de Logs:**
```bash
kubectl logs -n app-processing jobs/ingester-job -f
kubectl logs -n app-processing jobs/analyzer-job -f
```