import { test, expect } from '@playwright/test'
import { SOCIOS, entrarComoDuenia, registrarIngreso } from './comun'

// R3 · Cobro (transición de estados VENCIDA → ACTIVA), probado de punta a punta:
// navegador → web → API → base. Es el flujo que se rompió en producción con el BUG-02
// mientras las pruebas unitarias daban verde (falso negativo).

test('CP-10 · R3 · cobrar un plan a una membresía vencida la reactiva y lo deja entrar', async ({ page }) => {
  await entrarComoDuenia(page)

  // El cobro viaja a la API con el encabezado Idempotency-Key (el arreglo del BUG-01, que causó el BUG-02)
  const cobro = page.waitForRequest(r => r.method() === 'POST' && /\/api\/v1\/.*(pagos|membresias)/.test(r.url()))

  await page.goto('/pagos/nuevo')
  await page.getByPlaceholder('Buscá por nombre, apellido o DNI…').fill(SOCIOS.aCobrar.dni)
  await page.getByRole('button', { name: new RegExp(SOCIOS.aCobrar.nombre) }).click()
  await expect(page.getByText('Vencida', { exact: true })).toBeVisible()

  await page.getByRole('button', { name: /Efectivo/ }).click()
  await page.getByRole('button', { name: /^Cobrar \$/ }).click()

  const req = await cobro
  expect(req.headers()['idempotency-key'], 'el cobro manda Idempotency-Key').toBeTruthy()
  await expect(page.getByRole('heading', { name: 'Cobro registrado' })).toBeVisible()
  await expect(page.getByText(/La membresía queda activa hasta el/)).toBeVisible()

  // Transición VENCIDA → ACTIVA: ahora el mismo socio puede entrar
  await registrarIngreso(page, SOCIOS.aCobrar.dni)
  await expect(page.getByText(/^ACCESO PERMITIDO/)).toBeVisible()
})
