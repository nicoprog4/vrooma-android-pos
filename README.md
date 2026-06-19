# Vrooma Sistema Ventas

## Descripción
Vrooma Sistema Ventas es una aplicación móvil Android nativa diseñada para gestionar el inventario, catálogo de productos y ventas de una tienda en línea. Proporciona interfaces diferenciadas tanto para clientes (visualización de productos, carrito de compras) como para administradores (gestión de inventario, visualización de métricas).

## Problema que Resuelve
Muchos pequeños negocios carecen de una herramienta unificada y móvil para gestionar sus ventas e inventario en tiempo real. Vrooma soluciona esto proporcionando un sistema integrado con la nube que permite a los clientes comprar y a los administradores gestionar, todo desde un dispositivo móvil.

## Objetivo
El objetivo principal es ofrecer una solución de software profesional, mantenible y escalable, que sirva no solo como una herramienta funcional para el negocio, sino también como una demostración de buenas prácticas de ingeniería de software para revisión técnica y portafolio profesional.

## Tecnologías Utilizadas
*   **Lenguaje:** Kotlin
*   **Plataforma:** Android Nativo (SDK 24 a 36)
*   **Backend as a Service:** Firebase (Firestore, Auth, Storage)
*   **UI / UX:** Material Design, XML, ViewBinding
*   **Librerías Adicionales:** Glide (Imágenes), MPAndroidChart (Gráficos estadísticos)

## Resumen de Arquitectura
El proyecto implementa el patrón **MVVM (Model-View-ViewModel) adaptado con patrón Repositorio**, garantizando una clara separación de responsabilidades. La capa de UI está aislada de las interacciones directas con la base de datos gracias a los repositorios, los cuales manejan toda la lógica de acceso a datos mediante Firebase Firestore.
> Para más detalles, consulta [Arquitectura del Proyecto](docs/arquitectura.md).

## Instrucciones de Instalación
1. Clona este repositorio: `git clone <url-del-repositorio>`
2. Abre el proyecto en **Android Studio**.
3. Sincroniza el proyecto con Gradle.
4. Genera tu archivo `google-services.json` desde la consola de Firebase y colócalo en el directorio `/app`. (Ver plantilla en `app/google-services.json.example`).
5. Ejecuta la aplicación en un emulador o dispositivo físico.

## Configuración
Para configurar la base de datos, roles de administrador y despliegue de reglas de seguridad en Firebase, por favor consulta la documentación técnica:
> [Configuración de Firebase](docs/configuracion-firebase.md)

## Guía de Uso
*   **Clientes:** Al iniciar la app, los usuarios pueden registrarse o iniciar sesión. Podrán explorar categorías, ver el detalle de los productos, añadirlos al carrito y realizar compras.
*   **Administradores:** Iniciar sesión con la cuenta designada (ej. `admin@vrooma.com`) dará acceso a un panel de control avanzado para gestionar productos (CRUD) y visualizar gráficos de rendimiento (Dashboard).

## Estructura del Proyecto
```text
Vrooma-SistemaVentas/
├── app/
│   ├── src/main/java/com/vrooma/sistemaventas/app/
│   │   ├── adapter/       # Adaptadores para RecyclerViews
│   │   ├── firebase/      # Configuración específica de Firebase
│   │   ├── models/        # Entidades de dominio (Productos, Usuarios)
│   │   ├── repository/    # Capa de acceso a datos
│   │   ├── ui/            # Actividades y Fragmentos (Presentación)
│   │   └── utils/         # Clases utilitarias y extensiones
│   └── google-services.json.example
├── docs/                  # Documentación técnica
├── README.md              # Documentación principal
└── firestore.rules        # Reglas de seguridad de la base de datos
```

## Funcionalidades Principales
*   Catálogo de productos dinámico por categorías.
*   Carrito de compras persistente.
*   Autenticación segura de usuarios (Firebase Auth).
*   Panel de Administración (Gestión de inventario).
*   Dashboard de métricas con gráficos (MPAndroidChart).
*   Carga y gestión de imágenes en la nube (Firebase Storage).

## Capturas de Pantalla
*(Próximamente)*

## Mejoras Futuras
*   Implementación completa de MVVM con ViewModels y LiveData/StateFlow.
*   Ampliación de la cobertura de pruebas (Unit testing y UI testing con Espresso).
*   Integración de pasarela de pagos real.
*   Soporte para modo oscuro (Dark Mode).

## Autor
Nicolás - [Enlace al perfil]

## Licencia
Este proyecto es un trabajo de portafolio y está bajo derechos reservados salvo que se especifique lo contrario.
