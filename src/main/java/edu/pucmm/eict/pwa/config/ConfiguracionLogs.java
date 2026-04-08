package edu.pucmm.eict.pwa.config;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * Configuracion global de logging que registra informacion del servicio en el MDC al inicio.
 *
 * El MDC (Mapped Diagnostic Context) configurado aqui aplica al hilo principal (main).
 * Sin embargo, cada request HTTP se ejecuta en un hilo diferente del pool de Tomcat,
 * por lo que estos valores MDC NO se propagan automaticamente a los hilos HTTP.
 * Para los hilos HTTP, el MDC se configura en cada endpoint del controlador.
 *
 * En un proyecto real, una alternativa mas robusta seria implementar un filtro servlet
 * (javax.servlet.Filter / jakarta.servlet.Filter) o un HandlerInterceptor que inyecte
 * los valores comunes del MDC en cada request automaticamente, evitando la duplicacion
 * de codigo MDC.put() en cada metodo del controlador.
 *
 * @Configuration indica a Spring Boot que esta clase contiene definiciones de beans
 * y configuracion que debe procesarse al iniciar la aplicacion.
 */
@Configuration
public class ConfiguracionLogs {

    private static final Logger log = LoggerFactory.getLogger(ConfiguracionLogs.class);

    // @Value inyecta valores del archivo application.yml. La sintaxis ${propiedad:default}
    // permite especificar un valor por defecto si la propiedad no esta definida.
    @Value("${spring.application.name:servicio-ordenes}")
    private String nombreServicio;

    @Value("${spring.profiles.active:default}")
    private String perfilActivo;

    // @PostConstruct se ejecuta una sola vez despues de que Spring inyecta todas las dependencias.
    // Es util para logica de inicializacion que depende de valores inyectados.
    @PostConstruct
    public void inicializar() {
        MDC.put("servicio", nombreServicio);
        MDC.put("ambiente", perfilActivo);
        log.info("Logging inicializado para servicio={}, ambiente={}", nombreServicio, perfilActivo);
    }
}
