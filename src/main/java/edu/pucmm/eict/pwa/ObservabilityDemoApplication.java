package edu.pucmm.eict.pwa;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Clase principal de la aplicacion Spring Boot.
 *
 * La anotacion @SpringBootApplication combina tres anotaciones:
 * - @Configuration: marca esta clase como fuente de definiciones de beans.
 * - @EnableAutoConfiguration: activa la configuracion automatica de Spring Boot,
 *   que detecta las dependencias en el classpath (ej: Tomcat, Brave, Zipkin)
 *   y configura los beans necesarios sin intervencion manual.
 * - @ComponentScan: escanea el paquete actual y sub-paquetes buscando componentes
 *   como @Controller, @Service, @Configuration, etc.
 *
 * Al iniciar, Spring Boot auto-configura:
 * - Servidor Tomcat embebido en el puerto 8080.
 * - Micrometer Tracing con Brave para generar traceId/spanId automaticamente.
 * - Zipkin Reporter para enviar trazas al servidor Zipkin.
 * - Actuator con endpoints de monitoreo (health, metrics, info).
 */
@SpringBootApplication
public class ObservabilityDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(ObservabilityDemoApplication.class, args);
    }
}
