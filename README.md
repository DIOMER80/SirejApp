# SIREJ Móvil - Grupo 10 - Opción 2b

App Android en Kotlin Multiplatform para gestionar casos judiciales.
Cambio realizado: Filtro por Materia en lugar de filtro por Estado.

## Integrantes - Grupo 10 - Opción 2b
- Ruddy Chao
- Robin Salinas
- Diomer Condori
- Leonardo Cavero
- Alvaro Zambrana

## Opción Elegida
Opción 2b - Filtro por Materia

## Cambios Realizados
- `JudicialCase.kt`: Se creó `CaseMatter` con Todos, Civil, Penal, Familiar, Laboral
- `CaseListViewModel`: Se cambió `statusFilter` por `matterFilter`
- `CaseListScreen`: Se usan los chips de `CaseMatter.filters` y título SIREJ Móvil G-10 2B
- `SqlDelightCaseRepository` y `JudicialCase.sq`: Se cambió la consulta de `status` a `matter`

## Cómo correr
1. Abrir en Android Studio
2. Conectar celular con Depuración USB o usar emulador
3. Dar Run