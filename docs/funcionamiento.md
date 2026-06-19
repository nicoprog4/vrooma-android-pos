# Funcionamiento General

La aplicación **Vrooma-SistemaVentas** cuenta con dos flujos principales basados en el rol del usuario autenticado: **Cliente** y **Administrador**.

## Módulo Cliente (Tienda)
El cliente es el usuario final de la aplicación, encargado de visualizar y adquirir productos.

1. **Autenticación:** El cliente se registra o inicia sesión mediante correo y contraseña.
2. **Exploración:** En la pantalla principal, el cliente puede ver las categorías y la lista de productos disponibles. 
3. **Detalle del Producto:** Al seleccionar un producto, el cliente puede visualizar información detallada como la imagen, el stock, las descripciones y puede seleccionar opciones (si las hay).
4. **Carrito de Compras:** El cliente puede agregar productos al carrito. El sistema valida automáticamente el stock antes de agregarlos.
5. **Checkout:** Proceso de finalización de la compra. Al generarse un pedido (`Order`), se descuenta lógicamente el inventario y se genera la factura.
6. **Historial de Pedidos:** El cliente puede visualizar el estado y el historial de sus compras previas.

## Módulo Administrador (Dashboard & POS)
El administrador es el propietario de la tienda o un empleado con privilegios. Para ser considerado Administrador, la cuenta (ej. `admin@vrooma.com`) debe cumplir las condiciones estipuladas en el archivo `firestore.rules`.

1. **Dashboard (Panel Principal):** 
   - Visualización de métricas en tiempo real.
   - Gráficos integrados mediante la librería MPAndroidChart (Ventas vs Tiempo, Categorías más vendidas, etc.).
2. **Gestión de Inventario (CRUD):**
   - **Crear Productos:** Subida de imágenes a Firebase Storage, asignación de precios, stock, y categorías.
   - **Modificar / Eliminar:** Actualización de catálogos en tiempo real.
3. **Gestión de Pedidos:** Visualización de los pedidos realizados por todos los clientes y actualización de estados (Ej. "Enviado", "Entregado").

---

## Integración con Firebase

El funcionamiento depende casi exclusivamente de los servicios de Google Firebase:

- **Autenticación:** Firebase Auth valida la sesión del usuario para otorgar acceso a las pantallas principales.
- **Base de Datos:** Firestore sincroniza el inventario en tiempo real. Si un cliente compra el último producto, la app del administrador refleja el stock cero sin necesidad de recargar la pantalla.
- **Almacenamiento:** Las imágenes de los productos se suben, comprimen y sirven a través de Firebase Storage y se muestran fluidamente en los RecyclerViews mediante la librería **Glide**.
