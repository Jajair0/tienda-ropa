# 👗 Melody's

### Tu estilo, tu esencia

Una tienda de ropa en línea para descubrir prendas, armar tu carrito y seguir tus pedidos.
Construida con HTML, CSS, JavaScript, Java, Spring Boot y PostgreSQL.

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
| Servidor | Java 17 y Spring Boot |
| Base de datos | PostgreSQL |

---

## 🚀 Cómo ejecutarlo

### 1. Preparar la base de datos

En PostgreSQL, crea una base de datos llamada `tienda_ropa` y ejecuta el script [`database/tienda_ropa.sql`](database/tienda_ropa.sql). El script crea las tablas e inserta categorías y productos de ejemplo.

Con `psql`, puedes ejecutar el script desde la carpeta raíz:

```bash
psql -U postgres -d tienda_ropa -f database/tienda_ropa.sql
```

### 2. Configurar Java y PostgreSQL

Instala JDK 17 o superior y Maven. Configura las variables de entorno de conexión:

En PowerShell:

```powershell
$env:DB_HOST = "localhost"
$env:DB_PORT = "5432"
$env:DB_NAME = "tienda_ropa"
$env:DB_USER = "postgres"
$env:DB_PASSWORD = "tu_contraseña"
```

También puedes conservarlas en `backend/.env` con el formato `DB_HOST=localhost`, `DB_PORT=5432`, `DB_NAME=tienda_ropa`, `DB_USER=postgres` y `DB_PASSWORD=tu_contraseña`; Spring Boot carga ese archivo al arrancar desde `backend`. El backend usa esos valores por defecto, excepto la contraseña. No compartas ni subas tus credenciales al repositorio.

### 3. Arrancar la API Java

```bash
cd backend
mvn spring-boot:run
```

La API estará disponible en `http://localhost:3000`.

### 4. Abrir la tienda

Desde VS Code, abre `frontend/index.html` con Live Server. Inicia Live Server desde la carpeta raíz del proyecto para que también se puedan cargar las imágenes de `imagenes/`.

---

## 🗂️ Estructura del proyecto

```text
tienda-ropa/
├── backend/
│   ├── pom.xml            # Dependencias y compilación Maven
│   └── src/main/java/     # API REST Java con Spring Boot y JDBC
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
