# StyDrops Backend

## Información del Proyecto

### Integrantes
- Anais Llancapan
- Diego Sotelo

### Información Académica
- **Asignatura:** DESARROLLO FULLSTACK II
- **Sección:** 008v
- **Fecha Evaluación 3:** Martes 2 de Diciembre
- **Fecha Examen:** 10/12

### Proyecto
- **Backend:** stydrops-backend
- **Frontend:** StyDropsV2

---

## Descripción

Backend de la tienda StyDrops desarrollado con Spring Boot 3.2.0, Java 17, Maven, Spring Data JPA y MySQL. Proporciona una API REST completa para la gestión de usuarios y productos.

## Tecnologías

- **Spring Boot:** 3.2.0
- **Java:** 17
- **Maven:** Gestor de dependencias
- **MySQL:** Base de datos
- **Spring Data JPA:** Persistencia de datos
- **Lombok:** Reducción de código boilerplate
- **Jakarta Bean Validation:** Validación de datos
- **Swagger/OpenAPI:** Documentación de API

## Requisitos

- Java Development Kit (JDK) 17 o superior
- Maven 3.6 o superior
- MySQL 8.0 o superior
- Servidor MySQL ejecutándose en localhost:3306

## Configuración

1. Asegúrate de que MySQL esté ejecutándose
2. La base de datos `stydrops` se creará automáticamente si no existe
3. Configura las credenciales de MySQL en `src/main/resources/application.properties`

## Ejecución

```bash
mvn spring-boot:run
```

El servidor se iniciará en el puerto **8081**.

## Documentación de API

### Swagger UI

Accede a la documentación interactiva de la API en:

**http://localhost:8081/swagger-ui.html**

Desde Swagger UI puedes:
- Ver todos los endpoints disponibles
- Probar los endpoints directamente desde el navegador
- Ver los modelos de datos (DTOs)
- Ver la documentación completa de cada endpoint

### Documentación JSON

La documentación en formato JSON está disponible en:

**http://localhost:8081/api-docs**

## Endpoints Principales

### Usuarios
- `GET /api/users` - Listar todos los usuarios
- `GET /api/users/{id}` - Obtener usuario por ID
- `GET /api/users/search?query=` - Buscar usuarios
- `POST /api/users` - Crear nuevo usuario
- `POST /api/users/login` - Iniciar sesión
- `POST /api/users/forgot-password` - Solicitar recuperación de contraseña
- `POST /api/users/reset-password` - Restablecer contraseña
- `PUT /api/users/{id}` - Actualizar usuario
- `DELETE /api/users/{id}` - Eliminar usuario

### Productos
- `GET /api/products` - Listar todos los productos
- `GET /api/products/{id}` - Obtener producto por ID
- `POST /api/products` - Crear nuevo producto
- `PUT /api/products/{id}` - Actualizar producto
- `DELETE /api/products/{id}` - Eliminar producto

## Documentación Completa

Para información detallada sobre la integración y uso de las APIs, consulta el archivo:

**Documento_APIs_Integracion.md**

Este documento contiene:
- Arquitectura de integración
- Estándares de la API
- Autenticación y seguridad
- Descripción detallada de endpoints
- Buenas prácticas para integradores
- Manejo de errores

## Base de Datos

- **Base de datos:** stydrops
- **Puerto:** 3306
- **Usuario:** root (configurable en application.properties)
- **Contraseña:** (configurable en application.properties)

La base de datos se crea automáticamente al iniciar la aplicación si no existe.

## Datos Iniciales

Al iniciar la aplicación por primera vez, se cargan automáticamente:
- Usuario administrador: admin@stydrops.com / Admin123!
- Usuario cliente: cliente@test.com / Cliente123!
- Productos de ejemplo (Air Max 1, Corteiz Collection, Nike Dunk)

## CORS

El backend está configurado para aceptar peticiones desde:
- http://localhost:8080 (Frontend)
- http://localhost:5173 (Vite dev server)

## Estructura del Proyecto

```
stydrops-backend/
├── src/main/java/com/stydrops/backend/
│   ├── config/          # Configuraciones (CORS, OpenAPI, DataLoader)
│   ├── controller/      # Controladores REST
│   ├── dto/             # Data Transfer Objects
│   ├── entity/          # Entidades JPA
│   ├── exception/       # Manejo de excepciones
│   ├── repository/      # Repositorios JPA
│   └── service/         # Lógica de negocio
└── src/main/resources/
    └── application.properties  # Configuración de la aplicación
```
Credenciales Admin
Correo electrónico: admin@stydrops.com
Contraseña: Admin123!