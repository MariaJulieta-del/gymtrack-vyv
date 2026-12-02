# Pruebas de sistema con Playwright

Prueban GymTrack **de punta a punta**: un navegador real (Chrome) usa la web, que llama a la API, que guarda en la base.
Es el nivel que no cubren las pruebas unitarias y de integración (JUnit + Mockito): con esas en verde, el cobro
fallaba en producción por la configuración HTTP (BUG-02, falso negativo).

| Prueba | Requisito | Técnica de la matriz |
|---|---|---|
| CP-16 · ingreso denegado con la membresía vencida (ROJO) | R5 | Tabla de decisión, regla 3 |
| CP-17 · ingreso permitido con la membresía vigente (VERDE) | R5 | Tabla de decisión, regla 4 |
| CP-10 · cobrar un plan a una membresía vencida la reactiva | R3 | Transición de estados VENCIDA → ACTIVA |

Cada prueba lleva en el nombre el caso y el requisito (CP-xx · Rx): así se mantiene la trazabilidad con la matriz,
aunque Playwright no comparte un repositorio con JUnit ni JaCoCo (modelo de tostadora).

## Cómo correrlas

Atajo para la demo en vivo: `powershell -ExecutionPolicy Bypass -File e2e\demo-en-vivo.ps1` levanta el backend y la web
(si no están corriendo) y abre Playwright en modo UI. Paso a paso:

Se corren contra una **copia de prueba local** en modo demo (datos inventados que se recargan solos). Nunca contra producción.

1. Levantar el backend de prueba (base `gymtrack_vyv` en el puerto 5440 y API en el 8095):
   ```powershell
   powershell -ExecutionPolicy Bypass -File e2e\levantar-gymtrack.ps1
   ```
   Si falta el `.jar`: `cd <mi-app>\gymtrack-backend; .\mvnw.cmd -DskipTests package`.
2. En otra terminal, la web en modo demo (puerto 5176):
   ```powershell
   npm --prefix <mi-app>\gymtrack-frontend run dev -- --mode demolocal --port 5176 --strictPort
   ```
3. Las pruebas (en esta carpeta, `e2e`):
   ```powershell
   npm install          # la primera vez; usa el Chrome instalado, no descarga navegadores
   npm run ui           # modo UI: elegir una prueba, play, y recorrer cada paso con su captura
   npm test             # todas, en la terminal
   npm run reporte      # abre el reporte HTML de la última corrida
   npm run grabar       # codegen: hacés clics en la web y Playwright escribe la prueba
   ```

## Evidencia (sin conexión)

- `reportes/playwright/playwright-junit.xml`: resultado en el mismo formato que JUnit.
- `reportes/playwright/reporte-html/`: reporte HTML (`npx playwright show-report ../reportes/playwright/reporte-html`).
- `reportes/playwright/traza-CP-*.zip`: trazas paso a paso (`npx playwright show-trace ../reportes/playwright/traza-CP-10-cobro.zip`).
