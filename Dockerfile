# =============================================================================
# Dockerfile multi-stage para la aplicacion Spring Boot
# =============================================================================
# Multi-stage build: usa dos etapas para reducir el tamano de la imagen final.
# La primera etapa (build) contiene el JDK completo y las herramientas de compilacion.
# La segunda etapa (run) solo contiene el JRE y el JAR compilado.
# Resultado: imagen final mas pequena y sin herramientas de desarrollo innecesarias.

# ---------------------------------------------------------------------------
# ETAPA 1: Compilacion (build)
# ---------------------------------------------------------------------------
# Usa el JDK completo (eclipse-temurin:25) para compilar el codigo fuente.
# Esta etapa se descarta al final; solo se copia el JAR resultante.
FROM eclipse-temurin:25 AS build
WORKDIR /app
# Copia todo el proyecto al contenedor (el .dockerignore puede excluir archivos innecesarios).
COPY . .
# Compila el proyecto y genera el fat JAR (JAR ejecutable con todas las dependencias).
# --no-daemon: no inicia el daemon de Gradle (innecesario en contenedores efimeros).
RUN chmod +x gradlew && ./gradlew clean bootJar --no-daemon

# ---------------------------------------------------------------------------
# ETAPA 2: Ejecucion (run)
# ---------------------------------------------------------------------------
# Usa solo el JRE (Java Runtime Environment) en Alpine Linux para minimizar tamano.
# Alpine es una distribucion Linux minimalista (~5MB) ideal para contenedores.
FROM eclipse-temurin:25-jre-alpine
WORKDIR /app
# Crea el directorio /logs donde la app escribira los logs JSON.
# chmod 777: permisos abiertos para que cualquier usuario pueda escribir.
# Este directorio se monta como volumen compartido con Logstash en docker-compose.yml.
RUN mkdir -p /logs && chmod 777 /logs
# Copia el JAR compilado desde la etapa build. El patron *.jar asume que solo hay un JAR.
COPY --from=build /app/build/libs/*.jar app.jar
# ENTRYPOINT define el comando que se ejecuta al iniciar el contenedor.
# Las opciones de JVM y perfiles de Spring se pueden pasar via variables de entorno
# (ej: JAVA_OPTS, SPRING_PROFILES_ACTIVE) en el docker-compose.yml.
ENTRYPOINT ["java", "-jar", "app.jar"]
