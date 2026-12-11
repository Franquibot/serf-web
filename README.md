# SERF — Sistema Empresarial de Gestión de Reportes Financieros

Aplicación web de **FinanCorp S.A.** (sede central en España, filiales en Latinoamérica y Europa) que integra el
registro de productos importados, las ventas por filial, el inventario y la generación automática de reportes
financieros consolidados en **EUR**, con marca de agua y firma digital.

**Autor:** Eduardo Gonzales · Entrega individual

- **Lenguaje y framework:** Java 17 + Spring Boot 3.5 (Spring MVC + Thymeleaf), Maven.
- **Interfaz:** responsive (desktop y móvil), sin JavaScript obligatorio.
- **Datos:** en memoria, con datos de demostración de noviembre de 2026 (no requiere base de datos).

## Patrones de diseño aplicados

| Patrón | Clase(s) | Uso en SERF |
|---|---|---|
| Singleton (creacional) | `serf.config.ConfiguracionGlobal` | Moneda corporativa, tasas de cambio y filiales en un único punto. |
| Prototype (creacional) | `serf.reporte.Reporte`, `PlantillasReporte` | Cada reporte nace de una plantilla clonada (copia profunda). |
| Builder (creacional) | `serf.reporte.ReporteBuilder` | Arma el reporte paso a paso: encabezado, tablas, gráficos, conclusiones. |
| Composite (estructural) | `Seccion`, `Tabla`, `Parrafo`, `GraficoBarras` | Secciones y subsecciones tratadas de manera uniforme. |
| Decorator (estructural) | `MarcaDeAgua`, `FirmaDigital` | Añaden seguridad al reporte sin modificar su clase. |
| Facade (estructural) | `GeneradorReportesFacade` | Un único método por tipo de reporte para toda la complejidad. |

## Requisitos previos

| Herramienta | Versión | Cómo comprobar |
|---|---|---|
| JDK | 17 o superior | `java -version` |
| Git | cualquiera (solo para clonar) | `git --version` |

**No hace falta instalar Maven**: el proyecto incluye Maven Wrapper (`mvnw` / `mvnw.cmd`), que descarga la versión
correcta la primera vez (se necesita internet en la primera ejecución).

## Instalar y ejecutar

```powershell
# 1. Clonar el repositorio y entrar a la carpeta del proyecto
git clone <URL-DEL-REPOSITORIO>
cd serf-web

# 2. Ejecutar la aplicación (Windows PowerShell)
.\mvnw.cmd spring-boot:run

# En Linux o macOS:
# ./mvnw spring-boot:run
```

Cuando aparezca `Started SerfApplication`, abre en el navegador: **http://localhost:8080**

Para detenerla, pulsa `Ctrl + C` en la terminal. Si el puerto 8080 está ocupado, cambia `server.port` en
`src/main/resources/application.properties`.

## Ejecutar las pruebas

```powershell
.\mvnw.cmd test
```

Resultado esperado: **21 pruebas, 0 fallos**.

- `DominioTest` (13 pruebas): módulos de registro y ventas, conversión de monedas, validaciones y los seis patrones.
- `WebTest` (8 pruebas): pantallas, registro de productos y ventas, mensajes de error, generación y descarga de
  reportes y alta de filiales.

El informe detallado queda en `target/surefire-reports/`.

## Probar la aplicación (recorrido sugerido)

1. **Inicio:** ver el panel con ingresos, utilidad y gastos consolidados.
2. **Productos:** registrar un lote, por ejemplo código `SP-X02`, categoría Smartphone, costo `1800` CNY, filial Perú,
   stock `300`. El mensaje confirma el costo convertido a EUR (234.00 por unidad).
3. **Ventas:** registrar una venta en Perú de 100 unidades de `SP-X01` a `1450` (PEN). Se convierte a EUR y el stock
   baja automáticamente.
4. **Inventario:** comprobar que el stock de Perú disminuyó.
5. **Reportes:** elegir *Mensual*, año `2026`, mes `11`, y pulsar **Generar reporte** (o **Descargar .txt**). Al final
   del reporte aparecen la marca de agua y la firma digital SHA-256.
6. **Configuración:** agregar una filial nueva (por ejemplo Colombia con COP) y ver que queda disponible en los
   formularios sin cambiar código.
7. **Validaciones:** intentar vender más unidades que el stock o repetir un número de factura; la pantalla muestra el
   error y conserva el contexto.

Para arrancar sin datos de demostración, pon `serf.datos-demo=false` en `application.properties`.

## Estructura del proyecto

```
serf-web/
├── pom.xml                      Dependencias (Spring Web, Thymeleaf, pruebas)
├── mvnw, mvnw.cmd, .mvn/        Maven Wrapper
├── src/main/java/serf/
│   ├── SerfApplication.java     Punto de entrada de Spring Boot
│   ├── config/                  ConfiguracionGlobal (Singleton)
│   ├── modelo/                  Producto, Venta, Categoria, MetodoPago
│   ├── servicio/                RegistroProductos, ServicioVentas, Inventario
│   ├── reporte/                 Prototype, Builder, Composite, Decorator y Facade
│   └── web/                     Controladores, datos de demostración y manejo de errores
├── src/main/resources/
│   ├── templates/               Pantallas Thymeleaf
│   ├── static/css/estilos.css   Estilos responsive
│   └── application.properties
├── src/test/java/serf/          Pruebas unitarias y de la aplicación web
└── docs/                        Informe, presentación, guion, plan de usabilidad, guía de Figma y capturas
```

Las clases del dominio (`config`, `modelo`, `servicio`, `reporte`) no dependen de Spring: los patrones están en Java
puro y `serf.web.ConfiguracionBeans` solo se encarga de conectarlos.

## Problemas frecuentes

| Problema | Solución |
|---|---|
| `JAVA_HOME` no definido o `java` no se reconoce | Instalar JDK 17 y reabrir la terminal. |
| `Port 8080 was already in use` | Cerrar la otra aplicación o cambiar `server.port`. |
| Las tildes se ven como `├║` en la terminal | Ejecutar antes `[Console]::OutputEncoding = [System.Text.Encoding]::UTF8`. No afecta a la web. |
| Primera ejecución lenta | Maven descarga las dependencias; las siguientes veces es rápido. |

## Subir a GitHub y crear el prototipo Figma

Instrucciones paso a paso (cambiar de cuenta `gh`, crear repo, Figma):  
**`docs/ENTREGA_FIGMA_Y_GITHUB.md`**

UML StarUML ya generado: **`docs/uml/SERF.mdj`**

## Enlaces del proyecto (completar antes de EVA)

| Recurso | URL |
|---|---|
| Prototipo Figma | `https://www.figma.com/design/kcXmOUj0oRfvpqegta9Bi8/SERF-Prototipo` |
| Repositorio GitHub | `https://github.com/REEMPLAZAR-USUARIO/serf-web` |
| Sustentación PDF | `docs/sustentacion/Sustentacion_Tecnica_SERF.pdf` |

Guías: `docs/figma/`, `docs/uml/`, `docs/usabilidad/`, `docs/presentacion/`.
