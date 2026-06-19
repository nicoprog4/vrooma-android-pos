# Estructura del Proyecto

A continuación se detalla la estructura física y de paquetes del proyecto, y cómo está organizado el código fuente de la aplicación Android.

## Estructura Raíz

```text
Vrooma-SistemaVentas/
├── app/                      # Módulo principal de la aplicación Android
├── docs/                     # Documentación técnica del proyecto
├── .github/                  # Archivos de configuración y flujos de GitHub
├── gradle/                   # Scripts y envolturas del sistema Gradle
├── build.gradle.kts          # Configuración de compilación global
├── settings.gradle.kts       # Configuración del entorno multimodular (si aplica)
├── firebase.json             # Configuración de Firebase Local (Reglas, Hosting)
├── firestore.rules           # Reglas de Seguridad implementadas para Firestore
├── firestore.indexes.json    # Índices compuestos de Firestore
├── README.md                 # Documento principal del repositorio
└── CHANGELOG.md              # Historial de versiones y cambios
```

## Estructura del Código (app/src/main/java)

Todo el código fuente en Kotlin está encapsulado bajo el paquete `com.vrooma.sistemaventas.app`.

```text
com.vrooma.sistemaventas.app/
│
├── adapter/
│   # Contiene todos los adaptadores (Adapters) para los RecyclerViews.
│   # Estas clases enlazan los datos de las listas con los Layouts (XML).
│
├── firebase/
│   # Módulos y utilidades exclusivas para la interacción directa o configuración 
│   # de los SDKs de Firebase si se requieren configuraciones avanzadas.
│
├── models/
│   # Clases de Dominio (Data Classes).
│   # Ejemplos: Producto.kt, User.kt, Order.kt, Cart.kt, Invoice.kt.
│   # Reflejan la estructura exacta de los documentos de Firestore.
│
├── repository/
│   # Capa de Acceso a Datos (Data Access Layer).
│   # Ejemplos: OrderRepository.kt, ProductoRepository.kt.
│   # Único lugar del proyecto que ejecuta llamadas CRUD al SDK de Firebase.
│
├── ui/
│   # Capa de Presentación. 
│   # Contiene todas las Activities y Fragments.
│   # Las pantallas llaman a los repositorios para obtener o enviar datos.
│   # Ejemplos: AdminActivity.kt, CartActivity.kt, ProductDetailActivity.kt.
│
└── utils/
    # Clases y funciones utilitarias o extensiones de Kotlin.
    # Usado para formatear fechas, monedas o funciones compartidas.
```

## Directorio de Recursos (app/src/main/res)

```text
res/
├── layout/         # Interfaces visuales (archivos XML) para cada Activity/Fragment
├── drawable/       # Íconos, fondos e imágenes estáticas vectoriales (XML/PNG)
├── values/         # Archivos de recursos estáticos (strings.xml, colors.xml, themes.xml)
├── mipmap/         # Íconos de la aplicación en diferentes densidades
└── menu/           # Definiciones de los menús de navegación (BottomNavigationView, Toolbars)
```
