# GymTrack · Proyecto Integrador de Verificación y Validación

Artefactos del Dossier de V&V (UPC, Sede Villa Carlos Paz, Tecnicatura Superior en Desarrollo de Software, 2026).

**Sistema:** GymTrack, gestión de gimnasios de barrio (React + TypeScript, API REST en Java con Spring Boot, PostgreSQL).
**Alcance:** módulo Socios, membresías e ingreso (requisitos R1 a R10).

> El código fuente del producto es privado. Este repositorio contiene solo los artefactos de prueba: los scripts, los reportes de ejecución y de cobertura, la matriz, los defectos y los diagramas.

## Contenido

| Carpeta | Qué hay |
|---|---|
| [`pruebas/MatrizCasosPruebaTest.java`](pruebas/MatrizCasosPruebaTest.java) | Los 24 casos de la matriz (CP-01 a CP-24) automatizados con JUnit 5 y Mockito |
| [`reportes/junit/`](reportes/junit/) | Resultado de la corrida del 26/11/2026 (Surefire) |
| [`reportes/jacoco/index.html`](reportes/jacoco/index.html) | Cobertura de sentencias y de ramas (JaCoCo 0.8.14), sin las páginas de código fuente |
| [`docs/matriz.md`](docs/matriz.md) | Matriz de casos con su trazabilidad a los requisitos |
| [`docs/diagramas.md`](docs/diagramas.md) | Diagrama de transición de estados y tabla de decisión |
| [`docs/defectos.md`](docs/defectos.md) | Inspección estática (D1 a D6) y fallos BUG-01 a BUG-05 con su cadena causal |

## Cómo se ejecutó

Dentro del backend, sin modificar el `pom.xml`:

```
mvn org.jacoco:jacoco-maven-plugin:0.8.14:prepare-agent test org.jacoco:jacoco-maven-plugin:0.8.14:report
```

## Resultados (26/11/2026)

- **69 pruebas:** 68 pasaron y 1 falló. La que falló es CP-07, que detectó el defecto BUG-05 (sigue abierto).
- **Cobertura del módulo bajo prueba:** 42,8 % de sentencias y 46,6 % de ramas.
  - AsistenciaService, la regla de ingreso: 76,7 % de sentencias y 79,7 % de ramas.
- **Cobertura del backend completo:** 10,4 % de sentencias y 10,5 % de ramas. Antes de la matriz era 5,4 % de sentencias.

## Trazabilidad

Cada prueba lleva en el nombre el ID del caso, el requisito y la técnica: `CP-xx · Rx · técnica`. Cada defecto indica el caso que lo detectó y el commit que lo corrigió.

## Herramientas CASE (modelo de tostadora)

Las herramientas son independientes y no comparten un repositorio común:

- **JUnit 5 y Mockito:** ejecución de las pruebas. El resultado queda en archivos XML y TXT.
- **JaCoCo:** medición de la cobertura. El resultado queda en HTML y CSV.
- **Git y GitHub:** versionado de los archivos.

Maven las conecta mediante integraciones puntuales.
