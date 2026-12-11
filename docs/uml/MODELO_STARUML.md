# Modelo UML en StarUML

El archivo **`SERF.mdj`** ya está listo en esta carpeta. Ábrelo con StarUML:

1. Instala StarUML (https://staruml.io) o usa el que quedó instalado en `C:\Program Files\StarUML\StarUML.exe`.
2. **File → Open** → selecciona `docs/uml/SERF.mdj`.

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

## Exportar imágenes para el informe

1. Abre cada diagrama.
2. **File → Export Diagram → PNG** (o PDF).
3. Guarda las PNG en `docs/uml/export/` si quieres adjuntarlas.

## Regenerar el `.mdj`

Si lo borras o necesitas recrearlo:

```powershell
cd serf-web
powershell -ExecutionPolicy Bypass -File docs\uml\generar-mdj.ps1
```

Referencia alternativa: `uml-classes.puml` (PlantUML).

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
