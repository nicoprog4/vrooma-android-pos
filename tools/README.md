# tools

Top-up masivo de billeteras

Requirements
- Node.js (v14+)
- `npm install firebase-admin`
- Un archivo `serviceAccountKey.json` descargado desde Firebase Console → Project Settings → Service accounts → Generate new private key. Colocar el JSON en la carpeta `tools`.

Uso

```bash
cd tools
npm install firebase-admin
node topup_all_users.js
```

El script recorrerá todos los usuarios de Firebase Auth y:
- Si no existe el documento en `users/{uid}`, lo creará con `walletBalance: 900000.0`.
- Si existe, actualizará `walletBalance` a `900000.0`.
- Insertará un documento en `walletTransactions` por cada usuario como auditoría.
