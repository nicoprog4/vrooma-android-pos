# Estándares del Repositorio para IA

## Propósito

Este repositorio debe mantenerse como un proyecto de software profesional, apto para:

- Entrevistas técnicas
- Revisión por reclutadores
- Presentación en portafolio
- Trabajo en equipo
- Mantenimiento a largo plazo

El objetivo no es únicamente que el software funcione, sino garantizar calidad, mantenibilidad, documentación, seguridad y buenas prácticas de ingeniería de software.

---

## Principios Fundamentales

Prioriza siempre, en este orden:

1. Seguridad
2. Correctitud
3. Mantenibilidad
4. Legibilidad
5. Escalabilidad
6. Rendimiento
7. Experiencia del desarrollador

Nunca sacrifiques mantenibilidad por conveniencia a corto plazo.

---

## Reglas de Análisis del Repositorio

Antes de realizar cualquier modificación:

1. Analiza el repositorio completo de forma recursiva.
2. Comprende la arquitectura del proyecto.
3. Identifica tecnologías, frameworks, librerías y dependencias.
4. Identifica módulos, servicios, componentes, controladores, modelos, APIs, bases de datos, pruebas, scripts y archivos de configuración.
5. Comprende el funcionamiento general antes de proponer cambios.
6. Genera un resumen técnico cuando sea solicitado.

No asumas funcionalidades que no estén implementadas.

Trabaja siempre sobre la implementación real.

---

## Reglas para Modificaciones

Antes de modificar código:

- Explica el propósito del cambio.
- Explica los archivos afectados.
- Explica los posibles riesgos.
- Explica los beneficios esperados.

Evita refactorizaciones innecesarias.

No renombres, muevas, elimines o reestructures archivos sin justificación.

Prefiere cambios pequeños, enfocados y fáciles de rastrear.

---

## Estándares de Calidad de Código

Aplica estos principios siempre que sea posible.

### Clean Code

- Usa nombres descriptivos y significativos.
- Mantén funciones con una única responsabilidad.
- Reduce complejidad innecesaria.
- Evita duplicación de lógica.
- Evita comentarios redundantes.

### Principios SOLID

Aplica principios SOLID cuando sea apropiado.

### Separación de Responsabilidades

Mantén separadas las diferentes capas del sistema.

Ejemplos:

- Lógica de negocio
- Acceso a datos
- Configuración
- Presentación
- Infraestructura

Cada responsabilidad debe permanecer aislada siempre que sea posible.

---

## Estándares de Documentación

La documentación debe reflejar la realidad del proyecto.

Nunca documentes funcionalidades inexistentes.

Mantén:

- `README.md`

Y cuando corresponda:

- `docs/arquitectura.md`
- `docs/instalacion.md`
- `docs/funcionamiento.md`
- `docs/estructura-proyecto.md`
- `docs/api.md`
- `docs/base-datos.md`
- `docs/despliegue.md`
- `docs/decisiones-tecnicas.md`

La documentación debe ser comprensible para:

- Reclutadores
- Desarrolladores
- Líderes técnicos
- Futuros mantenedores

---

## Estándares para README

El README debe incluir:

1. Nombre del proyecto
2. Descripción
3. Problema que resuelve
4. Objetivo
5. Tecnologías utilizadas
6. Resumen de arquitectura
7. Instrucciones de instalación
8. Configuración
9. Guía de uso
10. Estructura del proyecto
11. Funcionalidades principales
12. Sección de capturas de pantalla
13. Mejoras futuras
14. Autor
15. Licencia

No generes descripciones genéricas.

Utiliza información específica del repositorio.

---

## Estándares de Estructura del Repositorio

Estructura recomendada:

```text
project/
├── src/
├── tests/
├── docs/
├── assets/
├── config/
├── scripts/
├── .github/
├── README.md
├── LICENSE
├── CHANGELOG.md
└── .gitignore