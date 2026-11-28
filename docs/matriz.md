# Matriz de casos de prueba

Precondición común: el servicio se construye con repositorios simulados (Mockito).

Pasos comunes:
1. Preparar los datos y los dobles.
2. Invocar el método.
3. Comparar el resultado con el esperado.

Se ejecutó el 28/11/2026 con la clase [`MatrizCasosPruebaTest`](../pruebas/MatrizCasosPruebaTest.java).

Técnicas: PE = partición de equivalencias · VL = valores límite · TD = tabla de decisión · TE = transición de estados.

| ID · Req. · Técnica | Descripción | Precondiciones | Paso: invocar | Datos de entrada | Resultado esperado | Resultado obtenido | Estado |
|---|---|---|---|---|---|---|---|
| CP-01 · R1 · PE válida | Alta con DNI nuevo | No existe el DNI | SocioService.crear | Ana Pérez, DNI 30456789 | Se crea activo | Se crea activo | Pasó |
| CP-02 · R1 · PE inválida | Alta con DNI repetido | El DNI ya existe | SocioService.crear | DNI 30456789 | Rechaza: «Ya existe un socio con ese DNI»; no guarda | Igual al esperado | Pasó |
| CP-03 · R1 · VL | Largo del DNI en la frontera | — | validarDatos | 12345 / 123456 / 1234567890 / 12345678901 | Inválido / válido / válido / inválido | Igual al esperado | Pasó |
| CP-04 · R2 · PE inválida | PIN obvio | — | PinService.esDebil | 1111, 0000, 1234, 9876, 1212, 2580 | Débil (rechazado) | Débil | Pasó |
| CP-05 · R2 · VL | Largo del PIN | — | PinService.esDebil | 839 / 8392 / 83921 | Débil / aceptado / débil | Igual al esperado | Pasó |
| CP-06 · R2 · PE | PIN = inicio o final del DNI | DNI 30456789 | PinService.esDebil | 3045, 6789 / 8392 | Débil, débil / aceptado | Igual al esperado | Pasó |
| CP-07 · R2 · PE inválida | PIN con letras | — | PinService.esDebil | 12a4 | Débil | Débil | Pasó |
| CP-08 · R3 · TE | Primer cobro | Socio activo sin membresía; plan mensual 30 días | MembresiaService.renovar | plan «mensual» | ACTIVA; inicio hoy; vence hoy + 30 | Igual al esperado | Pasó |
| CP-09 · R3 · TE | Renovar estando vigente | ACTIVA que vence en 10 días | renovar | plan MENSUAL | Vence en 40 días (no pierde días) | Igual al esperado | Pasó |
| CP-10 · R3 · TE | Renovar estando vencida | VENCIDA hace 3 días | renovar | plan MENSUAL | ACTIVA; inicio hoy; vence hoy + 30 | Igual al esperado | Pasó |
| CP-11 · R3 · TE inválida | Cobrar a un socio dado de baja | Socio inactivo | renovar | plan MENSUAL | Rechaza y no guarda | Igual al esperado | Pasó |
| CP-12 · R4 · VL | Día del vencimiento | ACTIVA | estaVigente | vence mañana / hoy / ayer | Vigente / vigente / no vigente | Igual al esperado | Pasó |
| CP-13 · R4 · TE | Membresía cancelada | CANCELADA, vence en 20 días | estaVigente | — | No vigente | No vigente | Pasó |
| CP-14 · R5 · TD r1 | Ingreso de socio dado de baja | Socio inactivo | registrarCheckin | DNI 30456789 | ROJO | ROJO | Pasó |
| CP-15 · R5 · TD r2 | Ingreso sin membresía | Sin membresía | registrarCheckin | DNI 30456789 | ROJO | ROJO | Pasó |
| CP-16 · R5 · TD r3 | Ingreso con cuota vencida | VENCIDA hace 3 días | registrarCheckin | DNI 30456789 | ROJO + «Debe renovar» | Igual al esperado | Pasó |
| CP-17 · R5 · TD r4 | Ingreso normal | ACTIVA, pase libre, vence en 30 días | registrarCheckin | DNI 30456789 | VERDE | VERDE | Pasó |
| CP-18 · R6 · TD r5 | Sin pases en el mes | Plan de 8 pases, 8 usados | registrarCheckin | DNI 30456789 | ROJO | ROJO | Pasó |
| CP-19 · R6 · TD r6 | Segundo ingreso del día sin pases | 8 de 8 usados; ya entró hoy | registrarCheckin | DNI 30456789 | Entra; «no consume» pase | Igual al esperado | Pasó |
| CP-20 · R6 · VL | Aviso de pocos pases (frontera 2) | Plan de 8 pases | registrarCheckin | 4 / 5 / 7 usados | VERDE / AMARILLO / AMARILLO | Igual al esperado | Pasó |
| CP-21 · R6 · VL | Aviso de vencimiento (frontera 5 días) | ACTIVA, pase libre | registrarCheckin | vence en 6 / 5 / 0 días | VERDE / AMARILLO / AMARILLO | Igual al esperado | Pasó |
| CP-22 · R5 · PE inválida | DNI inexistente en el kiosco | No existe el socio | registrarCheckin | DNI 99999999 | Error «No existe un socio…» | Igual al esperado | Pasó |
| CP-23 · R9 · TE | Baja lógica | Socio activo | SocioService.darDeBaja | motivo «mudanza» | Inactivo, estado INACTIVO; se guarda y no se borra | Igual al esperado | Pasó |
| CP-24 · R9 · TE inválida | Baja de alguien ya dado de baja | Socio inactivo | darDeBaja | motivo «OTRO» | Rechaza (IllegalStateException) | Igual al esperado | Pasó |
| CP-25 · R4/R5 · VL | La cuota venció ayer y la tarea de las 00:05 todavía no la pasó a VENCIDA | ACTIVA, venció ayer | registrarCheckin | DNI 30456789 | ROJO; el cartel dice «vencida» | ROJO; el cartel dice «Acceso denegado: membresía activa» | Falló → BUG-05 |
