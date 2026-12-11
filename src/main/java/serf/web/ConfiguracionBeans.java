package serf.web;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import serf.config.ConfiguracionGlobal;
import serf.reporte.GeneradorReportesFacade;
import serf.servicio.Inventario;
import serf.servicio.RegistroProductos;
import serf.servicio.ServicioVentas;

/**
 * Conecta las clases del dominio con Spring sin anotarlas: los patrones quedan en Java puro
 * y Spring solo se encarga de crear y compartir las instancias.
 */
@Configuration
public class ConfiguracionBeans {

    @Bean
    public ConfiguracionGlobal configuracionGlobal() {
        // Se expone el Singleton como bean para inyectarlo; sigue siendo la misma instancia única.
        return ConfiguracionGlobal.getInstancia();
    }

    @Bean
    public Inventario inventario() {
        return new Inventario();
    }

    @Bean
    public RegistroProductos registroProductos(Inventario inventario) {
        return new RegistroProductos(inventario);
    }

    @Bean
    public ServicioVentas servicioVentas(RegistroProductos registro, Inventario inventario) {
        return new ServicioVentas(registro, inventario);
    }

    @Bean
    public GeneradorReportesFacade generadorReportes(RegistroProductos registro, ServicioVentas ventas,
                                                     Inventario inventario) {
        return new GeneradorReportesFacade(registro, ventas, inventario);
    }
}
