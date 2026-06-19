# Vrooma - Sistema de Ventas (Point of Sale App)

![Android](https://img.shields.io/badge/Platform-Android-3DDC84?style=flat&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Language-Kotlin-7F52FF?style=flat&logo=kotlin&logoColor=white)
![Firebase](https://img.shields.io/badge/BaaS-Firebase-FFCA28?style=flat&logo=firebase&logoColor=black)
![License](https://img.shields.io/badge/License-MIT-blue.svg)
![Status](https://img.shields.io/badge/Status-Stable-brightgreen)

## Descripción
**Vrooma Sistema Ventas** es una aplicación móvil nativa para Android construida con Kotlin, diseñada como un sistema de Punto de Venta (POS) y tienda en línea. Proporciona una solución integral para pequeñas empresas, integrando sincronización de inventario en tiempo real, gestión de productos para administradores y una interfaz de e-commerce fluida para clientes.

## Problema que Resuelve
Muchas PyMEs gestionan su inventario mediante software antiguo de escritorio y carecen de catálogos digitales interactivos. Vrooma permite a los administradores operar todo el inventario desde sus bolsillos, y al mismo tiempo da a los clientes acceso a una plataforma móvil moderna para realizar pedidos.

## Objetivos
- Proveer una plataforma *mobile-first* escalable con almacenamiento nativo en la nube.
- Ofrecer un código estructurado que sirva de base sólida y escalable.
- Demostrar la integración de la suite de Firebase en un caso de uso real corporativo.

## Tecnologías Utilizadas
- **Lenguaje:** Kotlin
- **SDK:** Android Nativo (Min SDK 24, Target SDK 36)
- **Backend as a Service:** Firebase (Auth, Firestore NoSQL, Cloud Storage)
- **Componentes UI:** Material Design Components, ConstraintLayout, ViewBinding
- **Librerías Clave:** Glide (manejo eficiente de imágenes en caché), MPAndroidChart (visualización de métricas y analítica).

## Arquitectura
El proyecto utiliza una arquitectura **MVC Evolucionada** apalancada en el **Patrón Repositorio**. 
La interfaz de usuario y sus controladores lógicos se ubican en la capa de Actividades/Fragmentos (`ui/`), mientras que toda la lógica de obtención, parseo y envío de datos a Firebase está estrictamente encapsulada en la capa de datos (`repository/`). Esto prepara el terreno para una futura migración completa a Clean Architecture + MVVM.

> [!NOTE]
> Para más detalles, consulta las [Decisiones Técnicas](docs/decisiones-tecnicas.md) y la [Estructura Arquitectónica](docs/arquitectura.md).

## Requisitos y Configuración
Para compilar este proyecto requieres:
- **Android Studio** Ladybug o superior.
- **JDK 11**+
- Una cuenta de **Google Firebase**.

La app no se ejecutará sin los servicios en la nube configurados. Asegúrate de generar el archivo de tu proyecto de Firebase.
Para las instrucciones paso a paso, lee la [Guía de Instalación y Configuración](docs/instalacion.md).

## Funcionalidades Principales

**👤 Módulo de Cliente:**
- Catálogo dinámico con filtrado por categorías.
- Detalle extendido de producto con manejo de imágenes en caché.
- Carrito de compras persistente a través del dispositivo.
- Checkout, facturación local e historial de pedidos.

**🛡️ Módulo de Administrador (Dashboard):**
- Tablero analítico con métricas en vivo.
- CRUD Completo de Productos (creación, edición, actualización de stock).
- Recepción de órdenes de clientes en tiempo real.
- Carga nativa de imágenes desde galería/cámara directo a la nube.

*(Consulta el [Funcionamiento Completo](docs/funcionamiento.md))*

## Estructura del Proyecto
El código fuente está centralizado en `app/src/main/java/com/vrooma/sistemaventas/app/`:
- `models/`: Clases de Dominio (Data classes de Kotlin).
- `repository/`: Data Access Layer para Firebase.
- `ui/`: Vistas y Presentadores (Activities/Fragments).
- `adapter/`: Adaptadores dinámicos para los RecyclerViews.

## Roadmap y Mejoras Futuras
- [ ] Refactorización completa a Patrón MVVM usando `ViewModels` y `StateFlow`.
- [ ] Agregar Inyección de Dependencias (Hilt / Dagger).
- [ ] Incorporar Unit Testing (MockK, JUnit) en la capa de Repositorios.
- [ ] Incorporar UI Testing (Espresso).
- [ ] Desplegar integración continua (CI/CD) con GitHub Actions.

## Documentación Técnica Adicional
- [Documentación del Modelo de Base de Datos](docs/base-datos.md)
- [Guía de Estructura de Proyecto](docs/estructura-proyecto.md)
- [Guía de Despliegue en Tienda (AAB/APK)](docs/despliegue.md)

## Licencia
Este proyecto está licenciado bajo los términos de la Licencia MIT. Consulta el archivo [LICENSE](LICENSE) para más detalles.
