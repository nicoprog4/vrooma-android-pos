# Arquitectura del Proyecto

Este documento describe las decisiones arquitectónicas y tecnológicas detrás de **Vrooma-SistemaVentas**.

## Patrón de Arquitectura

El proyecto adopta una variante del patrón **MVVM (Model-View-ViewModel)** junto con el patrón **Repositorio**, que es el estándar recomendado para aplicaciones Android modernas. 

Esta separación de responsabilidades garantiza un código más mantenible, testeable y escalable.

### Capas Principales

1.  **Capa de Presentación (UI)**
    *   Ubicada en `app/src/main/java/com/vrooma/sistemaventas/app/ui/`
    *   Responsable de renderizar la interfaz y manejar las interacciones del usuario.
    *   No contiene lógica de negocio compleja ni acceso directo a datos.

2.  **Capa de Datos (Repository)**
    *   Ubicada en `app/src/main/java/com/vrooma/sistemaventas/app/repository/`
    *   Actúa como una única fuente de verdad (*Single Source of Truth*).
    *   Responsable de interactuar con Firebase (Firestore, Auth, Storage) y abstraer estos detalles de la capa de presentación o lógica de negocio.

3.  **Capa de Dominio / Modelos**
    *   Ubicada en `app/src/main/java/com/vrooma/sistemaventas/app/models/`
    *   Contiene las entidades de datos básicas que representan el dominio del negocio (ej. Productos, Usuarios, Categorías).

## Stack Tecnológico

*   **Lenguaje:** Kotlin
*   **Plataforma:** Android Nativo (minSdk 24, targetSdk 36)
*   **UI Components:** XML (ViewBinding / DataBinding habilitados), Material Design Components.
*   **Backend as a Service (BaaS):** Firebase
    *   *Firestore:* Base de datos principal NoSQL.
    *   *Authentication:* Gestión de usuarios.
    *   *Storage:* Almacenamiento de imágenes y recursos.
    *   *Analytics:* Seguimiento de uso.
*   **Librerías de Terceros:**
    *   `Glide`: Carga y caché de imágenes eficiente.
    *   `MPAndroidChart`: Generación de gráficos (Dashboard de Administrador).

## Gestión de Datos y Flujo

1.  La interfaz (Activity/Fragment) solicita datos.
2.  La petición se enruta a través del Repositorio.
3.  El Repositorio consulta Firestore.
4.  Los datos retornados (Modelos) son enviados de vuelta a la interfaz para su visualización.

Esta estructura cumple con los principios SOLID, particularmente el principio de responsabilidad única (SRP), manteniendo aisladas las operaciones de UI y red.
