package serf;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

/** Pruebas de la aplicación web completa (controladores, plantillas y reglas de negocio). */
@SpringBootTest
@AutoConfigureMockMvc
class WebTest {

    @Autowired
    private MockMvc mvc;

    @Test
    @DisplayName("Todas las pantallas cargan correctamente")
    void pantallas() throws Exception {
        for (String ruta : new String[] {"/", "/productos", "/ventas", "/inventario", "/reportes", "/configuracion"}) {
            mvc.perform(get(ruta)).andExpect(status().isOk());
        }
    }

    @Test
    @DisplayName("El panel muestra los datos de demostración")
    void panel() throws Exception {
        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Panel corporativo")))
                .andExpect(content().string(containsString("Perú")));
    }

    @Test
    @DisplayName("Registrar una venta válida redirige y confirma")
    void ventaValida() throws Exception {
        mvc.perform(post("/ventas")
                        .param("numeroFactura", "WEB-0001").param("fecha", "2026-11-20").param("pais", "Perú")
                        .param("codigoProducto", "SP-X01").param("cantidad", "5").param("precioUnitario", "1450")
                        .param("cliente", "Cliente Web").param("vendedor", "Vendedor Web")
                        .param("metodoPago", "TARJETA"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/ventas"))
                .andExpect(flash().attributeExists("mensaje"));
    }

    @Test
    @DisplayName("Una venta con stock insuficiente muestra el error y vuelve al formulario")
    void ventaSinStock() throws Exception {
        mvc.perform(post("/ventas").header("Referer", "http://localhost/ventas")
                        .param("numeroFactura", "WEB-0002").param("fecha", "2026-11-20").param("pais", "Perú")
                        .param("codigoProducto", "SP-X01").param("cantidad", "999999").param("precioUnitario", "1450")
                        .param("cliente", "C").param("vendedor", "V").param("metodoPago", "EFECTIVO"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/ventas"))
                .andExpect(flash().attribute("error", containsString("Stock insuficiente")));
    }

    @Test
    @DisplayName("Registrar un producto convierte el costo a EUR")
    void productoNuevo() throws Exception {
        mvc.perform(post("/productos")
                        .param("codigo", "AC-W01").param("nombre", "Cargador USB-C").param("descripcion", "65 W GaN")
                        .param("categoria", "ACCESORIO").param("costoImportacion", "100").param("monedaOrigen", "CNY")
                        .param("precioSugerido", "89.90").param("proveedor", "Shenzhen Power Ltd.")
                        .param("fechaImportacion", "2026-11-15").param("stockInicial", "50").param("paisDestino", "España"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("mensaje", containsString("EUR 13.00")));
    }

    @Test
    @DisplayName("El reporte mensual se genera con marca de agua y firma digital")
    void reporteMensual() throws Exception {
        mvc.perform(post("/reportes/generar").param("tipo", "MENSUAL").param("anio", "2026").param("mes", "11")
                        .param("trimestre", "4").param("firmante", "Área Contable"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("FIRMA DIGITAL")))
                .andExpect(content().string(containsString("CONFIDENCIAL")))
                .andExpect(content().string(containsString("1.1 Ingresos por país")));
    }

    @Test
    @DisplayName("El reporte se puede descargar como archivo")
    void descarga() throws Exception {
        mvc.perform(post("/reportes/descargar").param("tipo", "ANUAL").param("anio", "2026").param("mes", "1")
                        .param("trimestre", "1").param("firmante", "Gerencia"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString("attachment")))
                .andExpect(content().string(containsString("REPORTE ANUAL CONSOLIDADO")));
    }

    @Test
    @DisplayName("Agregar una filial nueva la deja disponible en la configuración")
    void nuevaFilial() throws Exception {
        mvc.perform(post("/configuracion/filiales").param("pais", "Colombia").param("moneda", "COP"))
                .andExpect(status().is3xxRedirection());
        mvc.perform(get("/configuracion"))
                .andExpect(content().string(containsString("Colombia")));
    }
}
