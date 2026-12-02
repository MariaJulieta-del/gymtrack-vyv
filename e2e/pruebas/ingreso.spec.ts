import { test, expect } from '@playwright/test'
import { SOCIOS, entrarComoDuenia, registrarIngreso } from './comun'

// R5 · Control de ingreso (tabla de decisión): pruebas de SISTEMA, de punta a punta.

test.describe('R5 · Control de ingreso', () => {
  test.beforeEach(async ({ page }) => { await entrarComoDuenia(page) })

  test('CP-16 · R5 · ingreso denegado con la membresía vencida (ROJO)', async ({ page }) => {
    await registrarIngreso(page, SOCIOS.vencido.dni)

    await expect(page.getByText('ACCESO DENEGADO', { exact: true })).toBeVisible()
    await expect(page.getByText(SOCIOS.vencido.nombre).first()).toBeVisible()
    await expect(page.getByText(/Acceso denegado: membresía vencida/).first()).toBeVisible()
  })

  test('CP-17 · R5 · ingreso permitido con la membresía vigente (VERDE)', async ({ page }) => {
    await registrarIngreso(page, SOCIOS.vigente.dni)

    await expect(page.getByText('ACCESO PERMITIDO', { exact: true })).toBeVisible()
    await expect(page.getByText(SOCIOS.vigente.nombre).first()).toBeVisible()
  })
})
