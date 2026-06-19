# Base de Datos y Colecciones

La base de datos de **Vrooma-SistemaVentas** está alojada en **Firebase Firestore**, una base de datos NoSQL documental. A continuación se detallan las colecciones principales y las reglas de seguridad.

## Colecciones Principales

### 1. `users`
Almacena la información del perfil del usuario, vinculada a Firebase Auth.
- **Campos:** `id` (UID), `nombre`, `email`, `rol` ("admin" o "user"), `fechaRegistro`.

### 2. `productos`
Inventario global de la tienda.
- **Campos:** `id`, `nombre`, `descripcion`, `precio` (Double), `stock` (Int), `categoriaId`, `imagenUrl`, `isActivo` (Boolean).

### 3. `categorias`
Metadatos de agrupación para los productos.
- **Campos:** `id`, `nombre`, `iconoUrl`.

### 4. `orders` (Pedidos)
Registra las transacciones ejecutadas por los clientes.
- **Campos:** `orderId`, `userId`, `items` (Array de objetos con producto, cantidad, precio unitario), `total` (Double), `estado` ("Pendiente", "Enviado", "Entregado"), `fechaCreacion`.

### 5. `carts` (Carritos)
Persiste el carrito de compras de un usuario para que pueda continuar desde otro dispositivo.
- **Documento ID:** Coincide con el UID del usuario.
- **Campos:** `items` (Array de sub-documentos).

---

## Reglas de Seguridad (Firestore Rules)

El archivo `firestore.rules` define la autorización estricta del modelo de negocio, basándose en la autenticación (Auth) y en campos del documento (Role).

> Puedes leer las reglas completas directamente en la raíz del repositorio: [`firestore.rules`](../firestore.rules)

**Ejemplo Lógico de las Reglas:**
- **Lectura de Productos:** Público. Cualquiera puede ver el catálogo.
- **Escritura de Productos:** Privado. Solamente usuarios con un documento en `users` donde su campo `role == "admin"` pueden crear o modificar productos.
- **Pedidos (Orders):**
  - **Lectura:** Un usuario solo puede leer sus propios pedidos. El administrador puede leer todos.
  - **Escritura:** El usuario puede crear pedidos con su UID. Solo el administrador puede cambiar el `estado` a "Enviado".

---

## Índices Compuestos
Algunas consultas complejas (por ejemplo, filtrar productos activos por categoría ordenados por fecha) requieren índices compuestos en Firestore.
Si implementas el proyecto desde cero, al ver los logs de Firestore la consola de Google te dará un link para crear los índices automáticamente, o puedes utilizar el archivo `firestore.indexes.json` con la Firebase CLI.
