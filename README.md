# 👗 Melody's

### Tu estilo, tu esencia

Una tienda de ropa en línea para descubrir prendas, armar tu carrito y seguir tus pedidos.
Construida con HTML, CSS, JavaScript, Node.js, Express y PostgreSQL.

---

## ✨ ¿Qué puedes hacer?

### Como cliente

- Explorar polos, pantalones, casacas y vestidos.
- Buscar productos y filtrar el catálogo por categoría.
- Agregar prendas al carrito y ajustar cantidades.
- Crear una cuenta e iniciar sesión.
- Consultar tus pedidos y marcar pedidos pendientes como pagados en **modo demostración**.

> **Importante:** el pago es simulado. No se procesan tarjetas ni se realiza ningún cobro real.

### Como administrador

- Consultar el resumen de la tienda.
- Gestionar productos, pedidos y usuarios desde el panel de administración.

---

## 🧰 Tecnologías

| Área | Herramientas |
| --- | --- |
| Interfaz | HTML, CSS y JavaScript |
| Servidor | Node.js y Express |
| Base de datos | PostgreSQL |

---

## 🚀 Cómo ejecutarlo

### 1. Preparar la base de datos

En PostgreSQL, crea una base de datos llamada `tienda_ropa` y ejecuta el script [`database/tienda_ropa.sql`](database/tienda_ropa.sql). El script crea las tablas e inserta categorías y productos de ejemplo.

Con `psql`, puedes ejecutar el script desde la carpeta raíz:

```bash
psql -U postgres -d tienda_ropa -f database/tienda_ropa.sql
```

### 2. Configurar el backend

Crea un archivo `backend/.env` con los datos de conexión de tu PostgreSQL:

```env
DB_HOST=localhost
DB_PORT=5432
DB_NAME=tienda_ropa
DB_USER=postgres
DB_PASSWORD=tu_contraseña
```

No compartas ni subas tus credenciales al repositorio.

### 3. Instalar y arrancar la API

```bash
cd backend
npm install
npm start
```

La API estará disponible en `http://localhost:3000`.

### 4. Abrir la tienda

Desde VS Code, abre `frontend/index.html` con Live Server. Inicia Live Server desde la carpeta raíz del proyecto para que también se puedan cargar las imágenes de `imagenes/`.

---

## 🗂️ Estructura del proyecto

```text
tienda-ropa/
├── backend/
│   └── src/
│       ├── config/        # Conexión con PostgreSQL
│       ├── controllers/   # Lógica de la API
│       ├── routes/        # Rutas del servidor
│       └── app.js         # Inicio de Express
├── database/
│   └── tienda_ropa.sql   # Tablas y datos de ejemplo
├── frontend/
│   ├── admin/             # Panel de administración
│   ├── css/               # Estilos
│   ├── js/                # Interacciones de la tienda
│   └── *.html             # Páginas
└── imagenes/              # Fotos de los productos
```

## 🔌 Rutas principales de la API

- `GET /api/productos` — catálogo de productos.
- `/api/usuarios` — registro e inicio de sesión.
- `/api/pedidos` — creación, consulta y pago de demostración de pedidos.
- `/api/admin` — funciones del panel de administración.

---

<p align="center">
  Hecho para quienes disfrutan encontrar su próximo look. ✨
</p>
