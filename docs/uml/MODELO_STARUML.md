# Modelo UML en StarUML

El archivo **`SERF.mdj`** se abre con StarUML (**File → Open**).

## Diagramas incluidos

| Diagrama | Nombre en StarUML | Contenido |
|---|---|---|
| Clases | `Clases-Dominio-y-Reportes` | Singleton, servicios, Composite, Prototype, Builder, Decorator, Facade y controladores |
| Secuencia | `Secuencia-Reporte-Mensual` | Usuario → Controller → Facade → Plantillas → Builder → Config → Decorators |
| Paquetes | `Arquitectura-Paquetes` | `serf.web`, `serf.servicio`, `serf.reporte`, `serf.config`, `serf.modelo` |

## Paquetes del modelo

| Paquete | Contenido |
|---|---|
| `serf.config` | `ConfiguracionGlobal` (estereotipo singleton) |
| `serf.modelo` | `Producto`, `Venta`, `Categoria`, `MetodoPago` |
| `serf.servicio` | `RegistroProductos`, `ServicioVentas`, `Inventario` |
| `serf.reporte` | Patrones de reportes |
| `serf.web` | Controladores Spring |

Referencia alternativa en texto: `uml-classes.puml` (PlantUML).

## Arquitectura en capas

```
[ Navegador ]
     │ HTTP
[ serf.web ]  Controladores Thymeleaf
     │
[ serf.servicio ]  RegistroProductos, ServicioVentas, Inventario
     │
[ serf.reporte ]  Facade, Builder, Prototype, Composite, Decorator
     │
[ serf.config ]  ConfiguracionGlobal (Singleton)
     │
[ serf.modelo ]  Producto, Venta, enums
```
