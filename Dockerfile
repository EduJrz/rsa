# ── Etapa 1: build ──────────────────────────────────────────────────────────
# Usa Maven + JDK 17 sobre Alpine para compilar y empaquetar
FROM maven:3.9-eclipse-temurin-17-alpine AS build

WORKDIR /app

# Copia primero el pom para aprovechar la caché de capas de Docker:
# si el pom no cambió, Maven no vuelve a descargar dependencias
COPY pom.xml .
RUN mvn dependency:go-offline -q

# Copia el código fuente y genera el JAR (sin tests, los tests corren en CI)
COPY src ./src
RUN mvn package -DskipTests -q

# ── Etapa 2: runtime ─────────────────────────────────────────────────────────
# Imagen final mínima: solo JRE 17 sobre Alpine (~90 MB vs ~500 MB en Ubuntu)
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

# Copia únicamente el JAR generado en la etapa anterior
COPY --from=build /app/target/*.jar app.jar

# Carpeta para los archivos PEM de las llaves RSA.
# Se monta como volumen en docker-compose.yml para persistir entre reinicios.
RUN mkdir -p /app/keys

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
