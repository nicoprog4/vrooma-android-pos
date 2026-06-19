/**
 * Script para poner el saldo de todos los usuarios en 900000 COP.
 * Requisitos:
 *  - Node.js
 *  - npm install firebase-admin
 *  - Un archivo de credenciales serviceAccountKey.json en la misma carpeta (creado desde Firebase Console > Project Settings > Service accounts)
 * Uso:
 *   node topup_all_users.js
 */

const admin = require('firebase-admin');
const fs = require('fs');

if (!fs.existsSync('./serviceAccountKey.json')) {
  console.error('Necesitas el archivo serviceAccountKey.json en esta carpeta.');
  process.exit(1);
}

admin.initializeApp({ credential: admin.credential.cert(require('./serviceAccountKey.json')) });
const db = admin.firestore();

async function ensureDocsAndTopUp() {
  console.log('Starting top-up to 900000 COP for all auth users...');
  let nextPageToken = undefined;
  do {
    const list = await admin.auth().listUsers(1000, nextPageToken);
    for (const user of list.users) {
      const uid = user.uid;
      const ref = db.collection('users').doc(uid);
      const snap = await ref.get();
      const now = Date.now();
      if (!snap.exists) {
        await ref.set({
          fullName: user.displayName || '',
          email: user.email || '',
          role: '',
          walletBalance: 900000.0,
          walletCurrency: 'COP',
          totalSpent: 0.0,
          totalOrders: 0,
          createdAt: now,
          updatedAt: now
        });
        console.log('Created user doc and topped up:', uid);
      } else {
        await ref.update({ walletBalance: 900000.0, updatedAt: now });
        console.log('Updated wallet for:', uid);
      }

      // Add audit transaction
      const txRef = db.collection('walletTransactions').doc();
      await txRef.set({
        userId: uid,
        type: 'ADMIN_TOPUP',
        amount: 900000.0,
        balanceBefore: snap.exists ? (snap.get('walletBalance') || 0.0) : 0.0,
        balanceAfter: 900000.0,
        description: 'Top-up masivo por administrador',
        createdAt: now
      });
    }
    nextPageToken = list.pageToken;
  } while (nextPageToken);

  console.log('Top-up completo.');
}

ensureDocsAndTopUp().catch(err => {
  console.error('Error:', err);
  process.exit(1);
});
