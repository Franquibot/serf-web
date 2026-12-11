# Guía paso a paso — Prototipo Figma (SERF)

Objetivo: entregar un **enlace compartido** de Figma con wireframes y prototipo interactivo que coincidan con la
aplicación web real (`serf-web`), en versiones **desktop** y **móvil**.

Referencias visuales: capturas en `../capturas/` (generadas desde la app en http://localhost:8080).

## Paso 1 — Cuenta y archivo
1. Entra a https://www.figma.com e inicia sesión (plan gratuito).
2. **New design file** → nombre: `SERF – Wireframes y prototipo`.
3. Crea dos páginas en el panel izquierdo:
   - `Wireframes (baja fidelidad)` — opcional si el tiempo apremia.
   - `Prototipo (alta fidelidad)` — obligatorio para el entregable.

## Paso 2 — Frames base
En la página **Prototipo**, crea dos tipos de frame (tecla **F**):

| Nombre del frame | Tamaño | Uso |
|---|---|---|
| Desktop | 1440 × 1024 | Inicio, Productos, Ventas, Inventario, Reportes, Configuración |
| Móvil | 390 × 844 | Las mismas 6 pantallas con menú colapsado |

## Paso 3 — Sistema de diseño (copiar de la app)
Crea **estilos** y **componentes** reutilizables:

| Elemento | Valor |
|---|---|
| Primario | `#1D4ED8` |
| Cabecera | `#1E3A8A`, texto blanco |
| Fondo | `#F3F4F6` |
| Tarjeta | `#FFFFFF`, borde `#D1D5DB`, radio 10 px |
| Texto | `#1F2937` / secundario `#6B7280` |
| Tipografía | Inter o Segoe UI, 16 px |

**Componentes:** `Header/Nav`, `Card`, `KPI`, `Input+Label`, `Button/Primary`, `Button/Secondary`, `Alert/Success`,
`Alert/Error`, `Table`.

## Paso 4 — Las 6 pantallas (contenido obligatorio)

### 1. Inicio (`/`)
- Cabecera SERF FinanCorp S.A. + menú: Inicio, Productos, Ventas, Inventario, Reportes, Configuración.
- Título: *Panel corporativo* — subtítulo: consolidado en EUR.
- **6 KPI:** Ingresos, Utilidad bruta, Gastos de importación, Ventas registradas, Productos, Filiales.
- Tabla *Ingresos por filial* (España, México, Perú).
- Tabla *Últimas ventas*.
- Botones: Registrar producto, Registrar venta, Generar reporte.

### 2. Productos (`/productos`)
- Formulario: código, nombre, descripción técnica, categoría, costo importación, moneda origen, precio sugerido,
  proveedor, fecha importación, stock inicial, filial destino.
- Tabla catálogo con columnas del enunciado.

### 3. Ventas (`/ventas`)
- Formulario: factura, fecha, filial, producto, cantidad, precio unitario (ayuda: moneda local), cliente, vendedor,
  método de pago.
- Historial de ventas.

### 4. Inventario (`/inventario`)
- Tabla: País, Código, Producto, Categoría, Stock.

### 5. Reportes (`/reportes`)
- Tipo (Mensual / Trimestral / Anual), año, mes (solo mensual), trimestre (solo trimestral), firmante.
- Botones: Generar reporte, Descargar .txt.
- Zona de *Reporte generado* (bloque monoespacio oscuro).

### 6. Configuración (`/configuracion`)
- Tabla filiales + formulario agregar filial.
- Tabla tasas EUR + formulario agregar/actualizar tasa.

## Paso 5 — Versión móvil
- Sustituir menú horizontal por botón **☰ Menú** que abre overlay o lista vertical.
- KPI y formularios en **una columna**.
- Tablas dentro de un contenedor con indicación visual de scroll horizontal.

Usa las capturas `movil-*.png` en `../capturas/` como guía.

## Paso 6 — Estados para el prototipo
Diseña variantes (duplicar frame y cambiar solo el estado):
- **Éxito:** banner verde (*Venta registrada… Stock actualizado*).
- **Error:** banner rojo (*Stock insuficiente en Perú…*).
- **Reporte generado:** texto con `CONFIDENCIAL` y `FIRMA DIGITAL`.
- **Reportes mensual:** ocultar campo Trimestre (como en la app con JS).

## Paso 7 — Prototipo interactivo
Pestaña **Prototype** (derecha):

| Desde | Clic en | Ir a | Acción |
|---|---|---|---|
| Inicio | Registrar producto | Productos | Navigate |
| Inicio | Registrar venta | Ventas | Navigate |
| Inicio | Generar reporte | Reportes | Navigate |
| Cualquier pantalla | Ítem del menú | Pantalla correspondiente | Navigate |
| Productos | Registrar producto | Productos + éxito | Navigate |
| Ventas | Registrar venta (ok) | Ventas + éxito | Navigate |
| Ventas | Registrar venta (sin stock) | Ventas + error | Navigate |
| Reportes | Generar reporte | Reportes + reporte visible | Navigate |
| Móvil | ☰ Menú | Menú abierto | Open overlay |

Flujo demo para la sustentación: **Inicio → Productos → Ventas → Inventario → Reportes**.

## Paso 8 — Compartir enlace (entrega EVA)
1. Botón **Share** (arriba a la derecha).
2. **Anyone with the link** → permiso **can view** (el docente solo necesita lectura).
3. Copia dos URLs:
   - Enlace al **archivo** de diseño.
   - Enlace al **modo Present** del prototipo (botón ▶ Present → Copy link).
4. Pega ambos en:
   - `docs/sustentacion/` (PDF de sustentación técnica).
   - README del repositorio (sección *Enlaces del proyecto*).

**Placeholder hasta que el grupo termine:**  
`https://www.figma.com/design/REEMPLAZAR-ID/SERF-Prototipo?node-id=0-1`

## Paso 9 — Coherencia con el código
Tras cambios en Figma por usabilidad, actualiza la app si aplica y documenta en
`docs/usabilidad/PRUEBAS_USABILIDAD.md`.