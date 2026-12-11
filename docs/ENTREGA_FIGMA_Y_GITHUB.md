# Cómo crear el prototipo Figma y subir el repo a GitHub

## 1. Figma — qué puedo y qué no puedo hacer yo

**No puedo sincronizar ni abrir tu cuenta de Figma desde aquí.** En Cursor no hay plugin ni API de Figma conectada.
Tú creas el archivo en Figma (gratis) y me pasas el enlace, o lo pegas tú en el PDF.

### Opción A (recomendada): importar la web real a Figma

1. En PowerShell, dentro de `serf-web`:
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```
2. Abre https://www.figma.com → **Design file** nuevo → nómbralo `SERF-Prototipo`.
3. Menú **Plugins → Browse plugins** → busca e instala **html.to.design**.
4. Ejecuta el plugin y pega, una por una:
   - `http://localhost:8080/`
   - `http://localhost:8080/productos`
   - `http://localhost:8080/ventas`
   - `http://localhost:8080/inventario`
   - `http://localhost:8080/reportes`
   - `http://localhost:8080/configuracion`
5. Importa en **Desktop (1280)** y en **Mobile (390)**.
6. Pestaña **Prototype**: conecta el menú y los botones entre frames.
7. **Share → Anyone with the link can view** → copia el enlace.
8. Pega ese enlace en:
   - `docs/sustentacion/sustentacion.html` (tabla de enlaces)
   - `README.md` (sección Enlaces)
   Luego regenera el PDF (ver abajo).

### Opción B: con las capturas que ya tienes

1. Crea frames Desktop 1280×900 y Mobile 390×844.
2. Arrastra las imágenes de `docs/capturas/` a cada frame.
3. Pon botones transparentes encima del menú y conéctalos en Prototype.
4. Comparte el enlace como arriba.

Detalle de pantallas: `docs/figma/GUIA_PROTOTIPO_FIGMA.md`.

---

## 2. GitHub — cambiar de cuenta y subir `serf-web`

Ahora mismo en esta PC la CLI está logueada como **Franquibot**, no como tu cuenta de estudiante.
**No subas el examen a Franquibot** salvo que sea a propósito.

### Paso A — Cerrar sesión y entrar con tu cuenta

Abre PowerShell y ejecuta:

```powershell
gh auth logout
gh auth login
```

Elige:
1. **GitHub.com**
2. **HTTPS**
3. **Login with a web browser** (te da un código; ábrelo en el navegador e inicia sesión con **tu** usuario de estudiante)

Comprueba:

```powershell
gh auth status
```

Debe aparecer **tu** usuario, no Franquibot.

### Paso B — Crear el repositorio y subir el código

Desde la carpeta `serf-web`:

```powershell
cd "C:\Users\Eduardo\Desktop\Examen\Patrones de Diseño de Software\serf-web"

git init
git add .
git commit -m "SERF: aplicación web con patrones de diseño"

# Crea el repo en TU cuenta (público o privado; si es privado, invita al docente)
gh repo create serf-web --public --source=. --remote=origin --push
```

Si prefieres privado:

```powershell
gh repo create serf-web --private --source=. --remote=origin --push
```

Luego, en GitHub → **Settings → Collaborators** → invita el usuario o correo del docente (solo lectura).

### Paso C — Pegar el enlace

El enlace quedará así: `https://github.com/TU-USUARIO/serf-web`

Pégalo en `sustentacion.html` y `README.md`, regenera el PDF.

---

## 3. Regenerar el PDF de sustentación

Después de cambiar nombres/enlaces en `docs/sustentacion/sustentacion.html`:

```powershell
$edge = "C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe"
$html = (Resolve-Path "docs\sustentacion\sustentacion.html").Path
$pdf  = Join-Path (Split-Path $html) "Sustentacion_Tecnica_SERF.pdf"
$url  = "file:///" + ($html -replace '\\','/')
& $edge --headless=new --disable-gpu --no-pdf-header-footer --virtual-time-budget=20000 "--print-to-pdf=$pdf" $url
```

---

## 4. Qué subes a EVA

1. PDF: `docs/sustentacion/Sustentacion_Tecnica_SERF.pdf`
2. Enlace Figma (en el PDF)
3. Enlace GitHub (en el PDF), con acceso de lectura para el docente
