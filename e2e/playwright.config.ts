import { defineConfig } from '@playwright/test'

/**
 * Pruebas de SISTEMA de GymTrack: un navegador real recorre la web y la API juntas,
 * igual que la recepcionista. Complementan las unitarias y de integración (JUnit + Mockito),
 * que no ven la configuración HTTP (por eso el BUG-02 fue un falso negativo).
 *
 * Corre contra la copia de prueba local (ver LEEME.md), nunca contra producción.
 */
export default defineConfig({
  testDir: './pruebas',
  timeout: 60_000,
  expect: { timeout: 15_000 },
  fullyParallel: false,
  workers: 1,
  retries: 0,
  reporter: [
    ['list'],
    ['html', { outputFolder: 'reporte-html', open: 'never' }],
    ['junit', { outputFile: '../reportes/playwright/playwright-junit.xml' }],
  ],
  use: {
    baseURL: process.env.GYMTRACK_URL ?? 'http://localhost:5176',
    channel: 'chrome',          // usa el Chrome instalado: no descarga navegadores
    locale: 'es-AR',
    timezoneId: 'America/Argentina/Cordoba',
    viewport: { width: 1280, height: 800 },
    trace: 'on',
    screenshot: 'on',
    actionTimeout: 15_000,
    navigationTimeout: 60_000,  // la primera vez el servidor puede tardar en despertar
  },
})
