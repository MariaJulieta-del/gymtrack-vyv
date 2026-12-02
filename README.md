# GymTrack · Proyecto Integrador de Verificación y Validación

Artefactos del Dossier de V&V (UPC, Sede Villa Carlos Paz, Tecnicatura Superior en Desarrollo de Software, 2026).

**Sistema:** GymTrack, gestión de gimnasios de barrio (React + TypeScript, API REST en Java con Spring Boot, PostgreSQL).
**Alcance:** módulo Socios, membresías e ingreso (requisitos R1 a R10).

> Este repositorio reúne solo los artefactos de V&V: los scripts, los reportes de ejecución y de cobertura, la matriz, los defectos y los diagramas. El código del sistema está en [MariaJulieta-del/mi-app](https://github.com/MariaJulieta-del/mi-app).

## Contenido

| Carpeta | Qué hay |
|---|---|
| [`pruebas/MatrizCasosPruebaTest.java`](pruebas/MatrizCasosPruebaTest.java) | Los 25 casos de la matriz (CP-01 a CP-25) automatizados con JUnit 5 y Mockito |
| [`reportes/junit/html/surefire.html`](reportes/junit/html/surefire.html) | Reporte de la corrida del 28/11/2026 (Surefire), con el detalle de cada prueba |
| [`reportes/jacoco/index.html`](reportes/jacoco/index.html) | Cobertura de sentencias y de ramas (JaCoCo 0.8.14), sin las páginas de código fuente |
| [`docs/matriz.md`](docs/matriz.md) | Matriz de casos con su trazabilidad a los requisitos |
| [`docs/diagramas.md`](docs/diagramas.md) | Diagrama de transición de estados y tabla de decisión |
| [`docs/defectos.md`](docs/defectos.md) | Inspección estática (D1 a D6) y fallos BUG-01 a BUG-05 con su cadena causal |
| [`e2e/`](e2e/LEEME.md) | Pruebas de sistema con Playwright (CP-10, CP-16 y CP-17): un navegador real recorre la web y la API |
| [`reportes/playwright/`](reportes/playwright/) | Resultado de Playwright en JUnit XML, reporte HTML y trazas paso a paso |

## Cómo se ejecutó

Dentro del backend, sin modificar el `pom.xml`:

```
mvn org.jacoco:jacoco-maven-plugin:0.8.14:prepare-agent test org.jacoco:jacoco-maven-plugin:0.8.14:report
```

## Resultados (28/11/2026)

- **71 pruebas** (29 unitarias, 1 de arranque y 41 de la matriz): 70 pasaron y 1 falló. La que falló es CP-25, que detectó el defecto BUG-05 (sigue abierto): a un socio con la cuota vencida el sistema no lo deja entrar, pero el cartel dice «membresía activa».
- **Cobertura del módulo bajo prueba:** 42,8 % de sentencias y 46,3 % de ramas.
  - AsistenciaService, la regla de ingreso: 76,7 % de sentencias y 79,7 % de ramas.
- **Cobertura del backend completo:** 14,0 % de sentencias y 11,0 % de ramas. El resto de los módulos se prueba con la suite de API, que no se mide con JaCoCo.

## Trazabilidad

Cada prueba lleva en el nombre el ID del caso, el requisito y la técnica: `CP-xx · Rx · técnica`. Cada defecto indica el caso que lo detectó y el commit que lo corrigió.

## Herramientas CASE (modelo de tostadora)

Las herramientas son independientes y no comparten un repositorio común:

- **JUnit 5 y Mockito:** ejecución de las pruebas. El resultado queda en archivos XML y TXT.
- **JaCoCo:** medición de la cobertura. El resultado queda en HTML y CSV.
- **Git y GitHub:** versionado de los archivos.
- **Playwright** (pruebas de sistema, para la demo en vivo): un navegador real usa la web y la API juntas, el nivel que las unitarias no cubren (por eso el BUG-02 fue un falso negativo). Deja su resultado en JUnit XML y HTML.

Maven las conecta mediante integraciones puntuales.
