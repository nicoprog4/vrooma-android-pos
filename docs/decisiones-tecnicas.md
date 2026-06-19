# Decisiones Técnicas (ADR - Architecture Decision Records)

Este documento registra las decisiones arquitectónicas y técnicas más relevantes tomadas durante el desarrollo de **Vrooma-SistemaVentas**, incluyendo el contexto, la decisión y sus consecuencias.

---

## ADR-001: Adopción del Patrón Repositorio sobre Acceso Directo a Firebase
**Estado:** Aceptado

**Contexto:**
Las aplicaciones que usan Firebase a menudo caen en el antipatrón de instanciar `FirebaseFirestore.getInstance()` directamente dentro de múltiples Activities o Fragmentos, lo que dispersa la lógica de base de datos por toda la aplicación e impide la mantenibilidad.

**Decisión:**
Se introdujo una capa de Repositorios (`repository/`) para encapsular todas las llamadas al SDK de Firebase.

**Consecuencias:**
- **Positivas:** La capa de presentación (`ui/`) desconoce el origen de los datos. Si en el futuro se migra de Firestore a otra base de datos, el impacto se limita a los repositorios.
- **Negativas:** Obligó a crear clases adicionales y métodos asíncronos para envolver llamadas simples del SDK.

---

## ADR-002: Uso de Arquitectura MVC Evolucionada (Retraso de MVVM)
**Estado:** Aceptado (como deuda técnica temporal)

**Contexto:**
El estándar moderno en Android recomienda usar MVVM (Model-View-ViewModel) con Clean Architecture. Sin embargo, por restricciones de tiempo y enfoque en el Time-to-Market, se inició el desarrollo usando Activities como Controladores.

**Decisión:**
Mantener la lógica de presentación y algunas reglas de negocio en las Activities, pero delegando el acceso a datos estrictamente a los Repositorios.

**Consecuencias:**
- **Positivas:** Permitió un desarrollo y despliegue rápido de la aplicación funcional.
- **Negativas:** Generó *Fat Activities* (Actividades con muchas líneas de código) e impide una cobertura adecuada de Unit Testing.
- **Mitigación:** Esta es la deuda técnica de mayor prioridad. La transición a ViewModels está planificada como una refactorización principal en futuras versiones.

---

## ADR-003: Uso de ViewBinding sobre `findViewById`
**Estado:** Aceptado

**Contexto:**
Buscar las referencias de vistas mediante `findViewById` es propenso a errores de nulos (NPE) y no garantiza type-safety en el casteo de vistas XML.

**Decisión:**
Se habilitó `viewBinding = true` en `build.gradle.kts` para generar clases de Binding de forma automática.

**Consecuencias:**
- **Positivas:** Acceso seguro (null-safe y type-safe) a los componentes de la interfaz. Código más limpio en Activities y Adapters.

---

## ADR-004: Firebase como Backend Completo (BaaS)
**Estado:** Aceptado

**Contexto:**
Se requería un backend con capacidad de escalar, autenticación, base de datos en tiempo real y almacenamiento de imágenes.

**Decisión:**
Utilizar la suite completa de Google Firebase (Firestore, Auth, Storage).

**Consecuencias:**
- **Positivas:** Reducción drástica del costo y tiempo operativo al no tener que desarrollar una API REST propia ni gestionar servidores. Sincronización en tiempo real nativa.
- **Negativas:** Riesgo de acoplamiento fuerte al ecosistema de Google (parcialmente mitigado por el ADR-001). Dependencia de las reglas de seguridad nativas de Firestore en lugar de endpoints de servidor controlados.
