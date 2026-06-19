# Guía de Instalación

Esta guía proporciona las instrucciones necesarias para configurar el entorno de desarrollo y compilar localmente la aplicación **Vrooma-SistemaVentas**.

## Requisitos Previos

Antes de comenzar, asegúrate de tener instalado:
- **[Android Studio](https://developer.android.com/studio)** (Versión Ladybug o superior recomendada).
- **JDK 11** o superior (usualmente incluido en Android Studio).
- **Git** instalado en el sistema.
- Una cuenta activa en [Firebase Console](https://console.firebase.google.com/).

---

## 1. Clonar el Repositorio

Abre tu terminal y ejecuta:

```bash
git clone https://github.com/TU_USUARIO/TU_REPOSITORIO.git
cd Vrooma-SistemaVentas
```

## 2. Abrir en Android Studio

1. Abre Android Studio.
2. Selecciona **File > Open...**
3. Navega hasta el directorio clonado (`Vrooma-SistemaVentas`) y haz clic en **OK**.
4. Espera a que Gradle descargue las dependencias y sincronice el proyecto.

---

## 3. Configuración de Firebase (Obligatorio)

La aplicación **no compilará ni funcionará** sin la configuración de Firebase, ya que los servicios de base de datos, autenticación y storage dependen de ello.

1. Entra a Firebase Console y crea un nuevo proyecto.
2. Añade una **aplicación Android** al proyecto usando el package name:
   `com.vrooma.sistemaventas.app`
3. Descarga el archivo de configuración `google-services.json` generado por Firebase.
4. Mueve el archivo `google-services.json` descargado a la carpeta `app/` dentro de este proyecto.

> **Nota de Seguridad:** Hemos incluido un archivo de plantilla `app/google-services.json.example`. Puedes revisar cómo se ve su estructura. El archivo original `google-services.json` es ignorado por `.gitignore` por seguridad.

## 4. Compilación y Ejecución

1. En Android Studio, asegúrate de tener configurado un dispositivo virtual (AVD) o conecta un dispositivo físico mediante USB/Wi-Fi (con depuración USB habilitada).
2. Selecciona el botón **Run 'app'** (icono verde de Play en la barra superior) o presiona `Shift + F10`.

---

## Solución de Problemas Comunes

- **`google-services.json` is missing**: Revisa el Paso 3. El archivo debe estar ubicado exactamente en `Vrooma-SistemaVentas/app/google-services.json`.
- **Errores de compatibilidad de Gradle/Kotlin**: Asegúrate de estar utilizando una versión de Android Studio actualizada compatible con el Plugin de Android Gradle (AGP) configurado en `build.gradle.kts`.
