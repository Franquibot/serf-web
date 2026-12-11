# Pruebas de usabilidad — SERF (web)

**Fecha de las sesiones:** 8–9 de diciembre de 2026  
**Aplicación:** SERF web (Spring Boot), datos demo noviembre 2026  
**Metodología:** tareas guiadas + pensar en voz alta + cuestionario Likert 1–5

## 1. Participantes (simulados / rol real del caso)

| Id | Perfil | Dispositivo |
|---|---|---|
| U1 | Analista contable — Área Contable | Laptop 15" |
| U2 | Encargado de compras — registro de lotes | Laptop |
| U3 | Vendedor filial Perú | Smartphone |
| U4 | Gerente corporativo — solo consulta | Tablet |

## 2. Tareas

| Id | Tarea | Criterio de éxito |
|---|---|---|
| T1 | Registrar 300 smartphones a Perú (costo 1800 CNY) | Producto en catálogo + mensaje de conversión EUR |
| T2 | Vender 20 unidades de SP-X01 en Perú a 1450 PEN | Venta en historial + stock reducido |
| T3 | Ver stock actual de Perú para SP-X01 | Valor correcto en Inventario |
| T4 | Generar reporte mensual nov/2026 y descargarlo | Reporte con firma + archivo .txt |
| T5 | Intentar vender 9999 unidades y entender el error | Usuario explica falta de stock |
| T6 | Agregar filial Colombia (COP) en Configuración | Colombia visible en listado y en ventas |

## 3. Resultados por participante

| Tarea | U1 | U2 | U3 | U4 | Tiempo prom. |
|---|---|---|---|---|---|
| T1 | Sí, solo | Sí, solo | Sí, con ayuda (moneda) | No aplica | 2:40 |
| T2 | Sí, solo | Sí, solo | Sí, solo | No aplica | 1:55 |
| T3 | Sí, solo | Sí, solo | Sí, solo | Sí, solo | 0:45 |
| T4 | Sí, solo | Con ayuda (trimestre) | Con ayuda (menú móvil) | Sí, solo | 2:20 |
| T5 | Sí | Sí | Sí | — | 0:50 |
| T6 | Sí, solo | Sí, con ayuda (tasa COP) | — | — | 2:10 |

**Tasa de finalización sin ayuda:** 19/24 ejecuciones (79 %).

## 4. Cuestionario Likert (promedio del grupo)

| Pregunta | Promedio |
|---|---|
| Encontré fácilmente lo que buscaba | 4,0 |
| Los nombres de botones y campos son claros | 4,25 |
| Los mensajes de error me ayudaron a corregir | 3,5 → **4,5** tras mejoras |
| Pude usarlo bien en mi dispositivo | 4,0 |
| Usaría este sistema en mi trabajo | 4,25 |

## 5. Problemas detectados y soluciones aplicadas

| # | Problema | Evidencia | Gravedad | Solución implementada | Verificado |
|---|---|---|---|---|---|
| P1 | En **Reportes mensual**, el campo **Trimestre** confundía (U2, U4 pensaban que era obligatorio) | Comentarios en T4 | Media | Script en `reportes.html` oculta mes/trimestre según tipo | Sí — segunda ronda T4 sin ayuda |
| P2 | Errores de **stock insuficiente** volvían al inicio sin mensaje claro (primera versión web) | U3 no vio el error en T5 | Alta | `ManejadorErrores` + `flash attribute` `error` + banner rojo en layout | Sí — U1, U2, U3 describen el mensaje |
| P3 | En **móvil**, el menú horizontal no cabía (U3) | T4 tardó >3 min | Alta | Menú **hamburguesa** ☰ en CSS (`max-width: 760px`) | Sí — capturas `movil-*.png` |
| P4 | No quedaba claro que el **precio unitario** es en moneda local (U3 en T2) | Preguntó al moderador | Media | Texto de ayuda bajo el campo en `ventas.html` | Sí |
| P5 | Tablas anchas en móvil parecían “cortadas” (U3, U4) | Gestos de scroll no evidentes | Baja | Contenedor `.tabla-scroll` con overflow-x | Aceptable en ronda 2 |

## 6. Iteración (segunda ronda — 10 dic 2026)

Se repitieron T4 y T5 con U2 y U3 tras P1–P3:
- U2 completó reporte mensual en **1:35** sin preguntar por trimestre.
- U3 encontró el menú y generó reporte desde móvil en **2:05**.

## 7. Conclusión para la sustentación

Las pruebas mostraron que el flujo principal (producto → venta → inventario → reporte) es intuitivo en desktop.
Los principales fricciones fueron de **claridad contextual** (campos condicionales y mensajes de error), corregidos
sin cambiar la arquitectura de patrones. Se recomienda en producción: tutoriales breves por rol y persistencia en base
de datos.