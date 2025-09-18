# 🛒 Servicio Carrito Arka

Microservicio de carrito de compras desarrollado en **Spring Boot** con arquitectura hexagonal. Maneja la gestión completa del carrito de compras con integración de inventario y validación de stock.

## 🚀 Características

- ✅ **Gestión de Carrito**: Crear, actualizar y eliminar carritos
- ✅ **Gestión de Items**: Agregar, modificar cantidad y eliminar items
- ✅ **Validación de Stock**: Integración con servicio de inventario
- ✅ **Carritos Abandonados**: Sistema de limpieza automática
- ✅ **Arquitectura Hexagonal**: Diseño limpio y mantenible
- ✅ **API REST**: Endpoints bien estructurados
- ✅ **Resilencia**: Fallback y circuit breaker patterns
- ✅ **Monitoreo**: Health checks y diagnósticos

## 🛠️ Tecnologías

- **Java 17+**
- **Spring Boot 3.x**
- **Spring Data JPA**
- **Spring Web**
- **Spring Scheduler**
- **Gradle**
- **H2/MySQL** (Base de datos)
- **Lombok**
- **MapStruct**
- **OpenFeign** (Comunicación entre servicios)

## 📋 Requisitos

- Java 17 o superior
- Gradle 8.x
- Servicio de Inventario (opcional para funcionalidad completa)

## 🚀 Instalación y Ejecución

### 1. Clonar el repositorio
```bash
git clone https://github.com/camig-cx/servicio-carrito-arka.git
cd servicio-carrito-arka
```

### 2. Configurar profiles
```bash
# Desarrollo
./gradlew bootRun --args='--spring.profiles.active=dev'

# Producción
./gradlew bootRun --args='--spring.profiles.active=prod'
```

### 3. Acceder a la aplicación
```
http://localhost:8081
```

## 📂 Estructura del Proyecto

```
src/main/java/com/arka/carrito/
├── application/           # Capa de aplicación
│   ├── dtos/             # DTOs de requests y responses
│   ├── mappers/          # Mappers con MapStruct
│   └── services/         # Servicios de aplicación
├── domain/               # Capa de dominio
│   ├── entities/         # Entidades del dominio
│   ├── exceptions/       # Excepciones específicas
│   ├── ports/           # Puertos de entrada y salida
│   ├── usecases/        # Casos de uso del negocio
│   └── valueobjects/    # Objetos de valor
└── infrastructure/       # Capa de infraestructura
    ├── adapters/        # Adaptadores de entrada y salida
    └── config/          # Configuraciones y jobs
```

## 🔗 Endpoints Principales

### Carrito
- `GET /api/carrito/{clienteId}` - Obtener carrito del cliente
- `POST /api/carrito/{clienteId}/items` - Agregar item al carrito
- `PUT /api/carrito/{clienteId}/items/{productoId}` - Actualizar cantidad
- `DELETE /api/carrito/{clienteId}/items/{productoId}` - Eliminar item
- `DELETE /api/carrito/{clienteId}` - Eliminar carrito completo

### Diagnósticos
- `GET /api/diagnostics/health` - Estado del servicio
- `GET /api/diagnostics/info` - Información del sistema

## 🔧 Configuración por Ambientes

### Desarrollo (application-dev.yml)
```yaml
server:
  port: 8081

spring:
  datasource:
    url: jdbc:h2:mem:carrito_dev
    username: sa
    password:

external-services:
  inventario:
    url: http://localhost:8080
    timeout: 5000
```

### Producción (application-prod.yml)
```yaml
server:
  port: 8081

spring:
  datasource:
    url: jdbc:mysql://localhost:3306/carrito_prod
    username: ${DB_USER}
    password: ${DB_PASSWORD}

external-services:
  inventario:
    url: ${INVENTARIO_SERVICE_URL}
    timeout: 3000
```

## 🔄 Funcionalidades Especiales

### Validación de Stock
El servicio valida automáticamente el stock disponible antes de agregar items:
- ✅ **Stock suficiente**: Item agregado exitosamente
- ⚠️ **Stock limitado**: Item agregado con advertencia
- ❌ **Sin stock**: Item rechazado

### Carritos Abandonados
Job automático que ejecuta cada hora para limpiar carritos inactivos:
- Marca carritos como abandonados después de 24 horas
- Libera recursos del sistema
- Logs detallados del proceso

## 🧪 Pruebas

```bash
# Ejecutar todas las pruebas
./gradlew test

# Ejecutar con perfil de test
./gradlew test -Dspring.profiles.active=test

# Reporte de cobertura
./gradlew test jacocoTestReport
```

## 📊 Monitoreo

### Health Check
```bash
curl http://localhost:8081/api/diagnostics/health
```

### Métricas del Sistema
```bash
curl http://localhost:8081/api/diagnostics/info
```

## 🚨 Manejo de Errores

El servicio incluye manejo centralizado de excepciones:
- `CarritoNoEncontradoException` - Carrito no existe
- `ItemNoEncontradoException` - Item no encontrado en carrito
- `ProductoNoDisponibleException` - Producto sin stock
- `ValidationException` - Errores de validación

## 🤝 Contribución

1. Fork el proyecto
2. Crea una rama para tu feature (`git checkout -b feature/nueva-funcionalidad`)
3. Commit tus cambios (`git commit -m 'Agregar nueva funcionalidad'`)
4. Push a la rama (`git push origin feature/nueva-funcionalidad`)
5. Abre un Pull Request

## 📄 Licencia

Este proyecto sin licencia.

## 👨‍💻 Autor

**Camilo** - [camig-cx](https://github.com/camig-cx)

---
*Microservicio desarrollado como parte de la arquitectura de e-commerce Arka*
