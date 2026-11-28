# Defectos

## Inspección estática (antes de ejecutar)

La revisión se hizo con una lista de chequeo sobre los requisitos R1 a R10 y sobre las clases que los implementan: SocioService, PinService, MembresiaService y AsistenciaService.

| ID | Ubicación | Defecto | Severidad |
|---|---|---|---|
| D1 | R4, R5 / `AsistenciaService.registrarCheckin` | El cartel de rechazo usa el estado guardado y no la fecha. Hasta que corre la tarea de las 00:05, una cuota vencida sigue ACTIVA y el cartel diría «membresía activa». Se confirmó al ejecutar las pruebas (BUG-05). | Baja |
| D2 | Especificación inicial | Mencionaba el estado PENDIENTE_PAGO, que no existe. Los estados reales son ACTIVA, VENCIDA y CANCELADA. | Media |
| D3 | R4 | No aclaraba si el día del vencimiento cuenta como vigente. El código lo toma como vigente (CP-12). | Baja |
| D4 | R6 | Estaba incompleto: no decía que faltar a una clase reservada consume un pase. | Media |
| D5 | AsistenciaService | Los umbrales de 2 pases y 5 días están escritos como números mágicos. | Baja |
| D6 | AsistenciaService / MembresiaService | Usa excepciones genéricas y llama a `LocalDate.now()` dentro de la lógica, lo que dificulta probar fechas. | Baja |

## Fallos (cadena causal IEEE 610.12: error → defecto → falla)

| Fallo | Error humano | Defecto | Falla observable | Sev. / prior. | Estado |
|---|---|---|---|---|---|
| BUG-01 · Doble cobro | No se previó el doble clic ni el reintento | El endpoint de cobro no era idempotente | Un solo cobro quedaba registrado dos veces | Alta / alta | Cerrado: Idempotency-Key y bloqueo |
| BUG-02 · Cobro bloqueado en producción | Al arreglar BUG-01 no se actualizó CORS (regresión) | El encabezado no estaba permitido en SecurityConfig | Con el frontend en otro dominio, el cobro no se registraba | Crítica / urgente | Cerrado el 13/11/2026 (commit 32bc8df) |
| BUG-03 · Errores técnicos | Se capturaban las excepciones de forma genérica | El DNI duplicado no se traducía a un error de negocio | Error 500 con texto SQL | Media / alta | Cerrado: 409 y 404 sin detalles técnicos |
| BUG-04 · Listado lento | La consulta se pensó para pocos socios | Se hacía una consulta por socio y no había índices | /membresias tardaba 16 s con 2.500 socios | Media / media | Cerrado: 0,1 s |
| BUG-05 · El cartel dice «activa» a una cuota vencida | Al escribir el mensaje se supuso que una cuota vencida ya tiene el estado VENCIDA | El mensaje usa el estado guardado y no la fecha de vencimiento | Socio con la cuota vencida ayer: «Acceso denegado: membresía activa. Debe renovar para ingresar.» (CP-25) | Baja / media | **Abierto.** Propuesta: decir «vencida» según la fecha y volver a correr CP-25 |
