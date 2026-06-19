# Arquitectura del Proyecto

## Visión General
El proyecto `Vrooma-SistemaVentas` está diseñado bajo un patrón de **Modelo-Vista-Controlador (MVC)** evolucionado, incorporando el **Patrón Repositorio** (Repository Pattern) para abstraer el acceso a los datos.

Aunque inicialmente proyectado para utilizar **MVVM (Model-View-ViewModel)**, la implementación actual concentra la lógica de interacción en la capa de Presentación (Activities) que interactúan directamente con los Repositorios. Esto forma parte de la deuda técnica documentada para ser refactorizada en el futuro.

---

## Capas de la Arquitectura Actual

### 1. Capa de Presentación (Vista / Controlador)
- **Componentes:** Actividades (`Activity`), Fragmentos (`Fragment`), Adaptadores (`Adapter`).
- **Responsabilidad:** Gestionar la Interfaz de Usuario (UI), reaccionar a eventos del usuario y solicitar datos a los repositorios.
- **Implementación:** Las Actividades funcionan tanto como Vistas (definiendo cómo se muestran los datos) como Controladores (gestionando la lógica de negocio y estado). Utilizan `ViewBinding` para interactuar con los layouts de manera segura.

### 2. Capa de Datos (Repositorios)
- **Componentes:** Clases dentro del paquete `repository` (Ej: `OrderRepository`, `UserRepository`).
- **Responsabilidad:** Actuar como intermediario entre la capa de presentación y las fuentes de datos (Firebase Firestore, Firebase Storage).
- **Implementación:** Centraliza toda la lógica de consultas, inserciones y actualizaciones a la base de datos. Asegura que la capa de presentación no interactúe directamente con el SDK de Firebase.

### 3. Capa de Dominio (Modelos)
- **Componentes:** Data classes de Kotlin en el paquete `models` (Ej: `Producto`, `User`, `Order`).
- **Responsabilidad:** Representar las entidades centrales del negocio y estructurar los datos extraídos de Firestore.

---

## Flujo de Datos

1. El **Usuario** interactúa con la UI (ej. pulsa "Comprar").
2. La **Activity** captura el evento, aplica lógica de negocio básica (ej. validar disponibilidad) y llama a un método asíncrono en el **Repository**.
3. El **Repository** se comunica con **Firebase Firestore** o **Storage** para procesar la transacción.
4. Una vez resuelto, el **Repository** devuelve el resultado (o error) a la **Activity** mediante callbacks o corrutinas.
5. La **Activity** actualiza la interfaz en el hilo principal basándose en el resultado.

---

## Deuda Técnica y Evolución (Hacia MVVM)

La arquitectura actual presenta áreas de mejora que están planificadas para refactorización:

1. **Fat Activities / Fat Repositories**: Algunas clases (como `AdminActivity` o `OrderRepository`) poseen demasiadas responsabilidades, violando el Principio de Responsabilidad Única (SRP).
2. **Falta de ViewModels**: La lógica de presentación y el estado de la UI están acoplados al ciclo de vida de la Activity. 
3. **Manejo de Estado**: Se recomienda introducir `StateFlow` o `LiveData` para hacer la UI reactiva a cambios de datos.

**Objetivo Futuro**: Migrar la lógica de negocio y presentación hacia un capa `ViewModel`, separando completamente el estado de la UI del ciclo de vida de las vistas de Android.
