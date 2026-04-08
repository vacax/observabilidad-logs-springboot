package edu.pucmm.eict.pwa.controlador;

import edu.pucmm.eict.pwa.servicio.OrdenServicio;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Controlador REST que expone los endpoints de ordenes.
 *
 * Conceptos clave de observabilidad demostrados aqui:
 *
 * 1. LOGGING ESTRUCTURADO: se usa SLF4J (Simple Logging Facade for Java) como fachada
 *    de logging. SLF4J no es un framework de logs, sino una API que delega en una
 *    implementacion concreta (en este caso Logback, incluido por defecto en Spring Boot).
 *    Esto permite cambiar de Logback a Log4j2 sin modificar el codigo fuente.
 *
 * 2. MDC (Mapped Diagnostic Context): es un mapa thread-local que permite adjuntar
 *    informacion contextual a todos los logs generados dentro del mismo hilo.
 *    Ejemplo: si pones "usuarioId" en el MDC, ese valor aparecera automaticamente
 *    en cada linea de log (tanto en consola como en JSON) sin tener que pasarlo
 *    explicitamente en cada llamada a log.info(). Es vital para correlacionar logs
 *    de una misma solicitud HTTP en sistemas distribuidos.
 *
 * 3. TRACE ID / SPAN ID: Micrometer Tracing (via Brave) inyecta automaticamente
 *    el traceId y spanId en el MDC de cada request HTTP. El traceId identifica
 *    toda la cadena de llamadas (ej: API Gateway -> Servicio A -> Servicio B),
 *    mientras que el spanId identifica cada operacion individual dentro de esa cadena.
 *    Esto permite buscar en Zipkin o Kibana todos los logs de una solicitud completa.
 */
@RestController
@RequestMapping("/api/ordenes")
public class OrdenControlador {

    // LoggerFactory.getLogger() crea un logger asociado a esta clase.
    // Por convencion, se usa la clase actual como nombre del logger para facilitar
    // la identificacion del origen de cada mensaje en los logs.
    private static final Logger log = LoggerFactory.getLogger(OrdenControlador.class);

    private final OrdenServicio ordenServicio;

    // Inyeccion de dependencias por constructor: Spring Boot resuelve automaticamente
    // la instancia de OrdenServicio y la pasa al controlador. Este patron es preferido
    // sobre @Autowired en campos porque facilita las pruebas unitarias y hace
    // explicitas las dependencias.
    public OrdenControlador(OrdenServicio ordenServicio) {
        this.ordenServicio = ordenServicio;
    }

    @GetMapping
    public List<Map<String, Object>> listarOrdenes() {
        // MDC.put() agrega valores al contexto del hilo actual. Estos valores se incluyen
        // automaticamente en cada log emitido por este hilo (ver logback-spring.xml).
        MDC.put("usuarioId", "usuario-demo");
        MDC.put("solicitudId", UUID.randomUUID().toString());
        try {
            log.info("Entrando al endpoint listarOrdenes");
            List<Map<String, Object>> ordenes = ordenServicio.obtenerOrdenes();
            log.info("Saliendo del endpoint listarOrdenes, retornando {} ordenes", ordenes.size());
            return ordenes;
        } finally {
            // IMPORTANTE: MDC.clear() limpia el contexto del hilo para evitar "contaminacion"
            // entre requests. Tomcat reutiliza hilos (thread pool), por lo que si no se limpia
            // el MDC, un request posterior podria heredar datos del request anterior.
            MDC.clear();
        }
    }

    @GetMapping("/{id}")
    public Map<String, Object> obtenerOrdenPorId(@PathVariable String id) {
        MDC.put("usuarioId", "usuario-demo");
        MDC.put("solicitudId", UUID.randomUUID().toString());
        // Agregar el ordenId al MDC permite filtrar en Kibana todos los logs
        // relacionados con una orden especifica, sin importar en que capa se generaron.
        MDC.put("ordenId", id);
        try {
            log.info("Entrando al endpoint obtenerOrdenPorId con id={}", id);
            Map<String, Object> orden = ordenServicio.obtenerOrdenPorId(id);
            log.info("Saliendo del endpoint obtenerOrdenPorId, orden encontrada para id={}", id);
            return orden;
        } finally {
            MDC.clear();
        }
    }

    @PostMapping
    public Map<String, Object> crearOrden(@RequestBody(required = false) Map<String, Object> cuerpo) {
        MDC.put("usuarioId", "usuario-demo");
        MDC.put("solicitudId", UUID.randomUUID().toString());
        try {
            log.info("Entrando al endpoint crearOrden");
            Map<String, Object> orden = ordenServicio.crearOrden();
            // El uso de {} (placeholders) en los mensajes de log es preferido sobre
            // concatenacion de strings (+). SLF4J solo resuelve los placeholders si el nivel
            // de log esta habilitado, evitando el costo de construir el string innecesariamente.
            log.info("Saliendo del endpoint crearOrden, orden creada con id={}", orden.get("id"));
            return orden;
        } finally {
            MDC.clear();
        }
    }

    /**
     * Endpoint que simula un error para demostrar como se registran excepciones en los logs.
     * En un sistema observable, los errores deben quedar registrados con suficiente contexto
     * (traceId, usuarioId, etc.) para facilitar el diagnostico sin necesidad de reproducir
     * el problema manualmente.
     */
    @GetMapping("/error")
    public Map<String, Object> provocarError() {
        MDC.put("usuarioId", "usuario-demo");
        MDC.put("solicitudId", UUID.randomUUID().toString());
        try {
            log.info("Entrando al endpoint provocarError");
            log.error("Error simulado provocado para demostrar observabilidad");
            throw new RuntimeException("Error simulado para pruebas de observabilidad");
        } finally {
            MDC.clear();
        }
    }
}
