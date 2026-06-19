# Guía de Despliegue (Release)

Este documento describe el proceso para generar una versión lista para producción del sistema Vrooma, como un APK compilado o un AAB para la Google Play Store.

---

## 1. Configuración de Firmas (Keystore)

Para publicar la app, debe estar firmada digitalmente con un Keystore.

1. Abre **Android Studio**.
2. Ve a la barra superior: `Build` > `Generate Signed Bundle / APK...`
3. Selecciona **Android App Bundle** (para Google Play) o **APK** (para instalación directa) y dale a `Next`.
4. Si no tienes un Keystore, pulsa `Create new...`:
   - Selecciona la ruta segura en tu PC para guardar el archivo `.jks`.
   - Rellena las contraseñas, tu alias y nombre, y mantén una validez de al menos 25 años.
   - **Guarda las contraseñas de manera segura (gestor de contraseñas).** Sin ellas, no podrás actualizar la app en el futuro.
5. Selecciona el alias, introduce la contraseña y dale a `Next`.

## 2. Compilación del Release

En la siguiente ventana:
1. Selecciona el **Build Variant** como `release`.
2. Haz clic en `Finish`.
3. Gradle compilará el proyecto, ofuscará el código si está habilitado en `build.gradle.kts` usando R8/Proguard, y generará el archivo empaquetado.
4. Android Studio mostrará un mensaje de éxito con el enlace a la carpeta `app/release/`.

---

## 3. Despliegue de Reglas de Firebase (Backend)

Al pasar a producción, asegúrate de que tus reglas de Firebase en la nube estén sincronizadas con tu repositorio.
Si tienes instalada la **Firebase CLI**, ejecuta:

```bash
firebase deploy --only firestore:rules
```

Esto enviará el archivo `firestore.rules` del repositorio a los servidores de producción de Google.

---

## 4. Mejores Prácticas antes del Despliegue

- **Probar en un entorno "Release":** A veces Proguard (ofuscador de código) rompe la serialización de clases de Firebase. Asegúrate de añadir las reglas `@Keep` a tus clases del paquete `models/` si tienes problemas de deserialización en el APK de Release.
- **Incrementar Versiones:** Antes de cada despliegue a la Play Store, debes incrementar `versionCode` (debe ser un entero mayor al anterior) y `versionName` en el archivo `app/build.gradle.kts`.
