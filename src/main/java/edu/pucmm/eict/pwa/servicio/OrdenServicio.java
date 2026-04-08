package edu.pucmm.eict.pwa.servicio;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Servicio de negocio que simula operaciones CRUD sobre ordenes.
 *
 * En este demo no se usa base de datos; los datos son estaticos para enfocarnos
 * en la observabilidad. En un proyecto real, aqui se inyectaria un repositorio JPA.
 *
 * Conceptos clave demostrados:
 *
 * 1. PROPAGACION DE TRAZAS: cuando el controlador invoca metodos de este servicio,
 *    Brave mantiene el mismo traceId/spanId en el MDC porque la ejecucion ocurre
 *    en el mismo hilo HTTP. Si este servicio llamara a otro microservicio via HTTP
 *    (RestClient/WebClient), Brave propagaria el traceId en los headers HTTP
 *    automaticamente, permitiendo trazabilidad end-to-end en Zipkin.
 *
 * 2. NIVELES DE LOG: se usan INFO para operaciones exitosas y ERROR para fallos.
 *    Los niveles estandar de SLF4J son: TRACE < DEBUG < INFO < WARN < ERROR.
 *    En produccion tipicamente se configura INFO o WARN para reducir volumen.
 *
 * 3. LATENCIA SIMULADA: Thread.sleep(100) en crearOrden() genera un span con
 *    duracion visible en Zipkin, permitiendo identificar cuellos de botella.
 */
@Service
public class OrdenServicio {

    private static final Logger log = LoggerFactory.getLogger(OrdenServicio.class);

    public List<Map<String, Object>> obtenerOrdenes() {
        log.info("Consultando todas las ordenes");
        // Datos simulados. En produccion estos vendrian de una base de datos.
        // Se usa List.of() y Map.of() (Java 9+) para crear colecciones inmutables.
        List<Map<String, Object>> ordenes = List.of(
                Map.of("id", "1", "producto", "Laptop", "monto", 1200.00, "estado", "COMPLETADA"),
                Map.of("id", "2", "producto", "Mouse", "monto", 25.50, "estado", "PENDIENTE"),
                Map.of("id", "3", "producto", "Teclado", "monto", 75.00, "estado", "ENVIADA")
        );
        log.info("Retornando {} ordenes", ordenes.size());
        return ordenes;
    }

    public Map<String, Object> obtenerOrdenPorId(String id) {
        log.info("Buscando orden con id={}", id);
        // Simula un caso de error: buscar la orden 999 lanza una excepcion.
        // Esto permite observar en los logs como se registra un ERROR con su traceId,
        // facilitando la correlacion con la traza en Zipkin.
        if ("999".equals(id)) {
            log.error("Orden no encontrada con id={}", id);
            throw new OrdenNoEncontradaException("Orden no encontrada con id: " + id);
        }
        Map<String, Object> orden = Map.of(
                "id", id,
                "producto", "Laptop",
                "monto", 1200.00,
                "estado", "COMPLETADA"
        );
        log.info("Orden encontrada: id={}, producto={}", id, orden.get("producto"));
        return orden;
    }

    public Map<String, Object> crearOrden() {
        log.info("Creando nueva orden");
        // Thread.sleep(100) simula latencia de una operacion costosa (ej: escritura en BD,
        // llamada a servicio externo). En Zipkin esta pausa se refleja como un span de ~100ms,
        // permitiendo identificar donde se consume el tiempo de respuesta.
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        String ordenId = UUID.randomUUID().toString().substring(0, 8);
        Map<String, Object> orden = Map.of(
                "id", ordenId,
                "producto", "Producto Nuevo",
                "monto", 99.99,
                "estado", "CREADA"
        );
        log.info("Orden creada: id={}, producto={}, monto={}", ordenId, orden.get("producto"), orden.get("monto"));
        return orden;
    }

    /**
     * Excepcion personalizada para ordenes no encontradas.
     * En un proyecto real, se combinaria con un @ControllerAdvice para retornar
     * respuestas HTTP 404 con un cuerpo JSON estandarizado, en lugar del 500 generico
     * que Spring Boot devuelve por defecto para excepciones no manejadas.
     */
    public static class OrdenNoEncontradaException extends RuntimeException {
        public OrdenNoEncontradaException(String mensaje) {
            super(mensaje);
        }
    }
}
