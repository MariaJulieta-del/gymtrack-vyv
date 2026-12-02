import { expect, type Page } from '@playwright/test'

/** Socios de los datos de prueba de la demo (se recargan solos, con las fechas corridas a hoy). */
export const SOCIOS = {
  vencido: { dni: '30171271', nombre: 'Bruno Pereyra Demo' },     // membresía VENCIDA
  vigente: { dni: '30179190', nombre: 'Micaela Sosa Demo' },      // ACTIVA, vence en más de 5 días, pase libre
  aCobrar: { dni: '30448436', nombre: 'Diego Sosa Demo' },        // VENCIDA: se le cobra un plan
}

/** Entra como la dueña del gimnasio de la demo: sin usuario ni contraseña. */
export async function entrarComoDuenia(page: Page) {
  await page.goto('/login')
  await page.getByRole('button', { name: /Entrar como dueño/ }).click()
  await expect(page.getByText('ADMIN', { exact: true })).toBeVisible()
}

/** Registra un ingreso por DNI en Control de Acceso y devuelve la tarjeta del resultado. */
export async function registrarIngreso(page: Page, dni: string) {
  await page.goto('/acceso')
  await expect(page.getByRole('heading', { name: 'Control de Acceso' })).toBeVisible()
  await page.getByLabel('DNI o ID del socio').fill(dni)
  await page.getByRole('button', { name: 'Registrar ingreso' }).click()
}
