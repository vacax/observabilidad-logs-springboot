# Observability Demo - Spring Boot + Zipkin + ELK Stack

Proyecto de demostración de observabilidad con trazas distribuidas (Zipkin) y gestión de logs estructurados (ELK Stack) usando Spring Boot 4.x.

## Prerrequisitos

- Java 25
- Gradle 9.4.1 (incluido via wrapper)
- Docker y Docker Compose

## Ejecución

### Solo la aplicación (desarrollo local)

```bash
./gradlew bootRun
```

La app estará disponible en http://localhost:8080

### Stack completo con Docker Compose

```bash
docker compose up --build
```

Esto levanta: la app Spring Boot, Zipkin, Elasticsearch, Logstash y Kibana.

## URLs importantes

| Servicio        | URL                          |
|-----------------|------------------------------|
| App             | http://localhost:8080         |
| Zipkin UI       | http://localhost:9411         |
| Kibana          | http://localhost:5601         |
| Elasticsearch   | http://localhost:9200         |

## Probar los endpoints

```bash
# Listar ordenes
curl http://localhost:8080/api/ordenes

# Buscar orden por ID
curl http://localhost:8080/api/ordenes/1

# Crear una orden
curl -X POST http://localhost:8080/api/ordenes -H "Content-Type: application/json" -d '{}'

# Provocar un error (orden no encontrada)
curl http://localhost:8080/api/ordenes/999

# Provocar una excepcion
curl http://localhost:8080/api/ordenes/error
```

## Buscar trazas en Zipkin

1. Abre http://localhost:9411
2. Selecciona el servicio `servicio-ordenes` en el dropdown
3. Haz clic en "Run Query" para ver las trazas recientes
4. Puedes buscar por `traceId` especifico pegandolo en la barra de busqueda superior
5. Haz clic en una traza para ver el detalle con spans y latencias

## Configurar Kibana

1. Abre http://localhost:5601
2. Ve a **Management** > **Stack Management** > **Index Patterns**
3. Crea un nuevo index pattern: `servicio-ordenes-logs-*`
4. Selecciona `@timestamp` como campo de tiempo
5. Ve a **Discover** para explorar los logs

### Buscar por traceId en Kibana

1. En **Discover**, usa el filtro KQL:
   ```
   traceId: "tu-trace-id-aqui"
   ```
2. Esto mostrara todos los logs asociados a esa traza distribuida, permitiendo correlacionar logs con trazas de Zipkin.
