# Guion de sustentación oral (8–10 minutos)

**Proyecto:** SERF — FinanCorp S.A.  
**Autor:** Eduardo Gonzales  
**Estructura:** 2 min contexto · 2 min diseño · 3 min patrones + demo · 2 min pruebas · 1 min cierre

---

## 1. Contexto y problema (≈2 min)

Buenos días. Presento **SERF**, el Sistema Empresarial de Gestión de Reportes Financieros de FinanCorp S.A.

La empresa importa tecnología desde China y vende en filiales de Latinoamérica y Europa; la **sede central está en España**.

Problemas: cada país manejaba datos en formatos distintos, la consolidación mensual era manual y no había reportes corporativos automáticos en una sola moneda.

SERF es una **aplicación web** que integra productos, ventas e inventario y genera reportes consolidados en **EUR**, con formato estándar, marca de agua y firma digital.

---

## 2. Diseño UX y arquitectura (≈2 min)

Usuarios: compras, ventas por filial, contabilidad y gerencia.

En **Figma** hay seis pantallas — Inicio, Productos, Ventas, Inventario, Reportes y Configuración — en desktop y móvil. El enlace del prototipo está en el PDF y en el README.

La arquitectura separa la **capa web** Spring MVC de un **dominio en Java puro** donde viven los patrones. En **StarUML** (`docs/uml/SERF.mdj`) están el diagrama de clases, el de secuencia del reporte mensual y el de paquetes.

En usabilidad detecté que el campo “trimestre” confundía en reportes mensuales (lo oculté con JavaScript), mejoré los mensajes de error de stock y el menú móvil tipo hamburguesa.

---

## 3. Patrones + demo en vivo (≈3 min)

| Patrón | Clase | Una frase |
|---|---|---|
| Singleton | `ConfiguracionGlobal` | Una sola configuración de moneda y tasas. |
| Prototype | `PlantillasReporte` | Cada reporte clona una plantilla. |
| Builder | `ReporteBuilder` | Se arma el reporte paso a paso. |
| Composite | `Seccion` | Secciones y subsecciones en árbol. |
| Decorator | `MarcaDeAgua` / `FirmaDigital` | Seguridad sin tocar la clase del reporte. |
| Facade | `GeneradorReportesFacade` | Un método genera todo. |

**Demo:** abrir http://localhost:8080 → Inventario (stock Perú SP-X01) → Ventas (mostrar conversión) → Reportes (mensual noviembre 2026, firmar y mostrar SHA-256).

---

## 4. Pruebas (≈2 min)

- **21 pruebas JUnit** (`DominioTest` + `WebTest`): conversiones CNY/PEN → EUR, stock, patrones, pantallas HTTP, descarga de reporte.
- **Usabilidad:** 4 perfiles simulados; mejoras iterativas documentadas en el PDF.

Comando: `.\mvnw.cmd test`

---

## 5. Cierre (≈1 min)

SERF cumple los cuatro objetivos del enunciado y los seis patrones. Código en GitHub, prototipo en Figma, UML en StarUML y sustentación en PDF.

¿Preguntas?

---

## Preguntas frecuentes (prepárate)

- **¿Por qué Singleton y no un `@Configuration` de Spring?** El Singleton es del dominio (Java puro); Spring solo lo expone como bean.
- **¿La firma digital es criptográfica real?** Es huella SHA-256 del contenido + firmante + fecha; no usa certificado (mejora futura).
- **¿Dónde está la persistencia?** En memoria para el caso práctico; se puede añadir JPA sin cambiar los patrones.
