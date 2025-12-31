FROM maven:3.9.6-eclipse-temurin-21 AS build
WORKDIR /app

# 1. Caché de dependencias: Copiamos solo el pom primero
COPY pom.xml .
RUN mvn dependency:go-offline -B

# 2. Construcción: Copiamos el código y generamos el FAT JAR
COPY src ./src
# Usamos 'package' porque el shade plugin se ejecuta en esa fase.
RUN mvn package -DskipTests

# Runtime
# Usamos JRE 21 (más ligero que el JDK completo)
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app

# Selección del JAR:
COPY --from=build /app/target/spark-warc-cleaner-1.0-SNAPSHOT.jar app.jar

# Variables de entorno
ENV MINIO_ENDPOINT="http://minio:9000"
ENV APP_LIMIT="0"

# Ajustar memoria para el driver de Spark en el contenedor
ENV JAVA_OPTS="-Xms512m -Xmx2g -XX:+UseG1GC"

# Ejecutar con las opciones de Java
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]