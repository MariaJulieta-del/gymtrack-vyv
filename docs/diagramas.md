# Diagramas

## Transición de estados de la membresía (R3, R4)

```mermaid
stateDiagram-v2
    [*] --> ACTIVA: cobro de plan (vence hoy + duración) · CP-08
    ACTIVA --> ACTIVA: cobro estando vigente (suma la duración al vencimiento) · CP-09
    ACTIVA --> VENCIDA: pasa la fecha de vencimiento (proceso diario 00:05) · CP-12
    VENCIDA --> ACTIVA: cobro de plan (empieza hoy) · CP-10
    ACTIVA --> CANCELADA: cancelación manual
    CANCELADA --> ACTIVA: cobro de plan
    note right of ACTIVA
      Vigente = ACTIVA y vencimiento >= hoy (CP-12, CP-13)
      No existe el fiado: solo se activa con un pago
    end note
```

## Estados del socio (R9)

```mermaid
stateDiagram-v2
    [*] --> Activo: alta (R1) · CP-01
    Activo --> Inactivo: baja lógica con motivo · CP-23
    Inactivo --> Inactivo: nueva baja → rechazada · CP-24
    Inactivo --> Inactivo: cobro de plan → rechazado · CP-11
```

## Tabla de decisión del ingreso (R5, R6)

Las condiciones se evalúan en orden. Un guion (—) significa que esa condición no importa.

| Regla | Socio activo | Membresía | Vigente | Ya entró hoy | Le quedan pases | Acción | Caso |
|---|---|---|---|---|---|---|---|
| 1 | No | — | — | — | — | ROJO: dado de baja | CP-14 |
| 2 | Sí | No tiene | — | — | — | ROJO: cobrar un plan | CP-15 |
| 3 | Sí | Tiene | No | — | — | ROJO: debe renovar | CP-16 |
| 4 | Sí | Tiene | Sí | No | Sí o libre | VERDE (AMARILLO si quedan ≤ 2 pases o vence en ≤ 5 días) | CP-17, CP-20, CP-21 |
| 5 | Sí | Tiene | Sí | No | No | ROJO: sin pases | CP-18 |
| 6 | Sí | Tiene | Sí | Sí | — | Entra sin consumir pase | CP-19 |
