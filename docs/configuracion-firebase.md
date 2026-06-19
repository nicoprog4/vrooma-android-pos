# Configuración de Firebase y Base de Datos

Este documento detalla las reglas de Firestore, el proceso de *seeding* (carga inicial de datos) y la configuración de roles administrativos.

## 1. Despliegue de Reglas de Firestore

Instala Firebase CLI e inicia sesión, luego despliega únicamente las reglas:

```bash
npm install -g firebase-tools
firebase login
firebase deploy --only firestore:rules
```

El archivo `firestore.rules` en la raíz del proyecto contiene las reglas recomendadas que:

*   Permiten lectura pública de `productos`, `categorias` y `colores`.
*   Permiten a los usuarios leer/escribir únicamente en sus propios documentos de `users` y `carts`.
*   Restringen la escritura exclusiva para administradores en `productos`, `categorias`, `colores` y `walletTransactions`.

## 2. Seed de Datos Iniciales (Seeder)

La aplicación incluye una función `Seeder.seedProducts()` que es llamada desde `MainActivity`. 
En la primera ejecución, esta función poblará categorías, colores y productos de muestra si las colecciones se encuentran vacías.

## 3. Usuario Administrador

Únicamente la cuenta con el correo `admin@vrooma.com` tendrá acceso a la interfaz de usuario de administrador. 
Asegúrate de que exista un usuario en Firebase Auth con este correo electrónico.

## 4. Próximos Pasos tras el Despliegue

1.  Después de desplegar las reglas, ejecuta la aplicación e inicia sesión como un cliente pre-cargado (*seeded*) (ver usuarios generados en `Seeder.kt`).
2.  Si encuentras errores de "permiso denegado" (*permission-denied*) después de desplegar las reglas, verifica el correo electrónico del usuario conectado y el documento correspondiente en la colección `users/{uid}`.
