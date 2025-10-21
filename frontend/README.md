# Frontend - Sistema de Carrito Arka

Frontend interactivo para probar el flujo completo del servicio de carrito Arka.

## Inicio Rápido (con Docker)

Si ya tienes los contenedores Docker corriendo (RabbitMQ, MySQL, inventario-service, servicio-carrito-arka, order-service, api-gateway), sigue estos pasos:

### 1. Verificar que los servicios estén corriendo

```bash
docker ps
```

Deberías ver los siguientes servicios activos:
- **rabbitmq** - Puerto 5672 (AMQP) y 15672 (UI)
- **mysql** - Puerto 3307
- **inventario-service** - Puerto 8080
- **servicio-carrito-arka** - Puerto 8081 (este es el que usa el frontend)
- **order-service** - Puerto 8084
- **api-gateway** - Puerto 8083

### 2. Verificar que el servicio de carrito esté funcionando

```bash
curl http://localhost:8081/api/v1/diagnostics
```

Si el servicio está funcionando correctamente, deberías recibir una respuesta con información del sistema.

### 3. Iniciar el frontend

El frontend es una aplicación HTML/CSS/JavaScript pura, sin necesidad de compilación ni instalación de dependencias.

**Opción 1: Abrir directamente en el navegador**

```bash
# Desde la raíz del proyecto
cd frontend

# macOS
open index.html

# Linux
xdg-open index.html

# Windows (PowerShell)
start index.html
```

**Opción 2: Usar un servidor HTTP simple (recomendado)**

```bash
# Desde el directorio frontend
cd frontend

# Con Python 3
python3 -m http.server 8000

# Con Node.js (si tienes http-server instalado)
npx http-server -p 8000

# Con PHP
php -S localhost:8000
```

Luego abre tu navegador en: **http://localhost:8000**

### 4. Comenzar a probar

1. El frontend se abrirá en la **Vista Cliente** por defecto
2. Puedes usar el **Cliente ID: 1** que viene por defecto
3. Haz clic en **"Cargar Carrito"** para ver si hay un carrito existente
4. Comienza a agregar productos al carrito

### Nota sobre CORS

Si encuentras errores de CORS en la consola del navegador (como `Access-Control-Allow-Origin`), significa que el servicio necesita tener habilitada la configuración CORS. Este proyecto ahora incluye la configuración CORS en `src/main/java/com/arka/carrito/infrastructure/config/CorsConfig.java`.

Si los contenedores Docker fueron construidos antes de agregar la configuración CORS, necesitarás:

1. **Reconstruir el servicio de carrito:**
   ```bash
   # Desde la raíz del proyecto servicio-carrito-arka
   ./gradlew clean build

   # O si usas Docker Compose desde el proyecto padre
   cd ../arka-microservices-ecosystem
   docker-compose build servicio-carrito-arka
   docker-compose up -d servicio-carrito-arka
   ```

2. **Verificar que el servicio se reconstruyó correctamente:**
   ```bash
   docker logs arka-microservices-ecosystem-servicio-carrito-arka
   ```

## Características

### Vista Cliente
- **Búsqueda de productos**: Listado y búsqueda de productos disponibles
- **Visualización de inventario**: Ver stock disponible en tiempo real
- **Gestión de carrito**: Agregar, eliminar y actualizar cantidades
- **Mensajes de stock**: Notificaciones sobre disponibilidad (stock completo, parcial, sin stock)
- **Finalizar pedido**: Proceso de checkout

### Vista Operario
- **Panel de órdenes**: Visualizar todos los carritos en el sistema
- **Filtros por estado**: ABIERTO, CERRADO, ABANDONADO
- **Detalle de carrito**: Ver información completa de cada carrito
- **Gestión de estados**: Cerrar, abandonar o reactivar carritos

## Estructura de Archivos

```
frontend/
├── index.html          # Estructura HTML principal
├── styles.css          # Estilos CSS
├── config.js           # Configuración de API y utilidades
├── client.js           # Lógica de vista cliente
├── operator.js         # Lógica de vista operario
├── app.js              # Controlador principal
└── README.md           # Esta documentación
```

## Cómo Usar

### 1. Iniciar el Backend

Primero, asegúrate de que el servicio de carrito esté corriendo:

```bash
# En la raíz del proyecto
./gradlew bootRun
```

El servicio debe estar disponible en `http://localhost:8081`

### 2. Abrir el Frontend

Simplemente abre el archivo `index.html` en tu navegador:

```bash
# Opción 1: Abrir directamente
open frontend/index.html  # macOS
xdg-open frontend/index.html  # Linux
start frontend/index.html  # Windows

# Opción 2: Usar un servidor HTTP simple
cd frontend
python3 -m http.server 8000
# Luego abre http://localhost:8000 en tu navegador
```

### 3. Probar el Flujo Completo

#### Como Cliente:

1. **Buscar productos**
   - Usa el cuadro de búsqueda para filtrar productos
   - Observa el stock disponible de cada producto

2. **Agregar al carrito**
   - Selecciona la cantidad deseada
   - Haz clic en "Agregar"
   - Observa los mensajes de stock (completo, limitado, sin stock)
   - El carrito se actualiza automáticamente

3. **Gestionar el carrito**
   - Aumentar/disminuir cantidades con los botones +/-
   - Eliminar productos
   - Observar cómo se libera el stock al eliminar

4. **Finalizar pedido**
   - Haz clic en "Finalizar Pedido"
   - El operario podrá ver esta orden

#### Como Operario:

1. **Ver órdenes**
   - Cambia a "Vista Operario"
   - Se cargan todos los carritos (simulados)
   - Filtra por estado: ABIERTO, CERRADO, ABANDONADO

2. **Gestionar carrito**
   - Haz clic en un carrito para ver detalles
   - Opciones disponibles según el estado:
     - **ABIERTO**: Cerrar o Abandonar
     - **ABANDONADO**: Reactivar
     - **CERRADO**: Solo lectura

## Configuración

### Cambiar URL del Backend

Edita `config.js`:

```javascript
const API_CONFIG = {
    BASE_URL: 'http://localhost:8081',  // Cambia esto si es necesario
    // ...
};
```

### Productos de Prueba

El frontend incluye 10 productos de prueba en `config.js`. Puedes modificar `MOCK_PRODUCTS` para agregar más:

```javascript
const MOCK_PRODUCTS = [
    { id: 1, nombre: 'Producto', precio: 100.00, stock: 10 },
    // ... agregar más productos
];
```

## Flujo de Datos

### Agregar Producto al Carrito

```
Cliente selecciona producto y cantidad
    ↓
POST /api/v1/carritos/agregar
    {
        clienteId: 1,
        productoId: 27,
        cantidad: 5
    }
    ↓
Backend reserva stock
    ↓
Respuesta con carrito actualizado + mensajes de stock
    ↓
Frontend muestra:
    - Carrito actualizado
    - Mensajes de stock (completo/limitado/sin stock)
    - Notificación de éxito/advertencia
```

### Actualizar Cantidad

```
Cliente modifica cantidad (+/-)
    ↓
PUT /api/v1/carritos/{id}/items
    {
        itemId: 501,
        nuevaCantidad: 3
    }
    ↓
Backend ajusta reserva de stock (libera o reserva más)
    ↓
Frontend actualiza carrito y muestra mensajes
```

### Eliminar Item

```
Cliente elimina producto
    ↓
DELETE /api/v1/carritos/{id}/items/{itemId}
    ↓
Backend libera stock reservado
    ↓
Frontend muestra mensaje de stock liberado
```

## Características Especiales

### Visualización de Stock

El frontend muestra 3 estados de stock con colores:

- **Verde**: Stock disponible (> 5 unidades)
- **Amarillo**: Stock limitado (1-5 unidades)
- **Rojo**: Sin stock (0 unidades)

### Mensajes de Stock

Después de cada operación, se muestran mensajes detallados:

- **STOCK_DISPONIBLE**: Todo el stock solicitado fue asignado
- **STOCK_LIMITADO**: Solo se asignó stock parcial
- **SIN_STOCK**: No hay stock disponible
- **STOCK_LIBERADO**: Stock devuelto al inventario

### Notificaciones Toast

Sistema de notificaciones tipo toast en la esquina superior derecha:

- **Success** (verde): Operación exitosa
- **Error** (rojo): Error en operación
- **Warning** (naranja): Advertencia (ej: stock limitado)
- **Info** (azul): Información general

### Estados del Carrito

- **ABIERTO**: Carrito activo, se pueden hacer cambios
- **CERRADO**: Carrito procesado, sin cambios permitidos
- **ABANDONADO**: Carrito inactivo, stock liberado

## Limitaciones Conocidas

### Funcionalidades que requieren endpoints adicionales:

1. **Listar todos los carritos**: Actualmente usa datos simulados
   - Requiere: `GET /api/v1/carritos`

2. **Cerrar carrito**: No hay endpoint
   - Requiere: `PUT /api/v1/carritos/{id}/cerrar`

3. **Abandonar carrito manualmente**: Solo se hace automáticamente
   - Requiere: `PUT /api/v1/carritos/{id}/abandonar`

4. **Reactivar carrito**: No hay endpoint
   - Requiere: `PUT /api/v1/carritos/{id}/reactivar`

5. **Crear orden**: El checkout solo simula la acción
   - Requiere: `POST /api/v1/ordenes` (servicio externo)

## Próximos Pasos

Para una implementación completa, considera:

1. **Backend**:
   - Agregar endpoints faltantes para gestión de estados
   - Implementar servicio de órdenes
   - Agregar endpoint para listar todos los carritos
   - Endpoint para obtener productos (actualmente usa mock)

2. **Frontend**:
   - Integrar con servicio de productos real
   - Agregar paginación para listas largas
   - Implementar búsqueda en tiempo real
   - Agregar filtros avanzados en vista operario
   - Implementar WebSockets para actualizaciones en tiempo real

3. **Seguridad**:
   - Agregar autenticación (JWT)
   - Validar permisos de operario
   - Implementar CORS adecuadamente

## Tecnologías Utilizadas

- HTML5
- CSS3 (con gradientes y animaciones)
- JavaScript Vanilla (ES6+)
- Fetch API para requests HTTP
- LocalStorage (potencial para persistencia)

## Diseño

- **Colores principales**: Púrpura (#667eea, #764ba2)
- **Diseño responsivo**: Se adapta a diferentes tamaños de pantalla
- **Animaciones suaves**: Transiciones de 0.3s
- **Iconos**: Emojis para mejor UX
- **Tarjetas**: Diseño tipo card con sombras y hover effects

## Compatibilidad

- Chrome 90+
- Firefox 88+
- Safari 14+
- Edge 90+

## Soporte

Para problemas o sugerencias, consulta la documentación del backend o contacta al equipo de desarrollo.
