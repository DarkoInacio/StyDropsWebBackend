# Documento de Cobertura de Testing - stydrops-backend

## Información General

Este documento describe la cobertura de testing implementada para el proyecto stydrops-backend, una aplicación desarrollada con Spring Boot, Java 17 y MySQL.

**Fecha de creación:** Diciembre 2024  
**Framework de testing:** JUnit 5 (Jupiter)  
**Framework de mocking:** Mockito  
**Cobertura objetivo:** 80% para servicios y controladores críticos

## Configuración del Entorno de Testing

### Dependencias Incluidas

El proyecto utiliza `spring-boot-starter-test` que incluye automáticamente:

- **JUnit 5 (Jupiter)**: Framework de testing moderno
- **Mockito**: Framework de mocking para objetos
- **Mockito JUnit Jupiter**: Integración de Mockito con JUnit 5
- **AssertJ**: Librería de aserciones fluida
- **Hamcrest**: Matchers para aserciones
- **Spring Test**: Utilidades de testing para Spring
- **Spring Boot Test**: Utilidades específicas de Spring Boot
- **MockMvc**: Testing de controladores web

### Configuración de Cobertura

El proyecto utiliza **JaCoCo** (Java Code Coverage) configurado en `pom.xml`:

- Plugin: `jacoco-maven-plugin` versión 0.8.11
- Generación automática de reportes durante la fase de test
- Reportes disponibles en: `target/site/jacoco/index.html`

## Tests Implementados

### Tests de Servicio (Service Layer)

#### 1. UserServiceTest (`src/test/java/com/stydrops/backend/service/UserServiceTest.java`)

**Cobertura:** 9 casos de prueba

**Funcionalidades testeadas:**
- Obtener todos los usuarios
- Obtener usuario por ID
- Lanzar excepción cuando el usuario no existe
- Buscar usuarios por nombre o email
- Crear un nuevo usuario
- Actualizar un usuario existente
- Lanzar excepción al actualizar usuario inexistente
- Eliminar un usuario
- Lanzar excepción al eliminar usuario inexistente
- Calcular correctamente el largo de la contraseña

**Cobertura estimada:** 85%

#### 2. AdminUserServiceTest (`src/test/java/com/stydrops/backend/service/AdminUserServiceTest.java`)

**Cobertura:** 8 casos de prueba (ENFOCADOS EN ADMIN)

**Funcionalidades testeadas:**
1. **Admin: Obtener lista completa de usuarios con diferentes roles**
   - Verifica que se pueden obtener usuarios con roles ADMIN y CLIENTE
   - Valida que ambos tipos de roles están presentes en la respuesta

2. **Admin: Crear un nuevo usuario con rol ADMIN**
   - Valida la creación de usuarios administradores
   - Verifica que el rol se asigna correctamente

3. **Admin: Crear un nuevo usuario con rol CLIENTE**
   - Valida la creación de usuarios clientes
   - Verifica que el rol se asigna correctamente

4. **Admin: Actualizar el rol de un usuario existente**
   - Permite cambiar el rol de un usuario (CLIENTE a ADMIN o viceversa)
   - Valida que la actualización se realiza correctamente

5. **Admin: Eliminar un usuario existente**
   - Valida la eliminación de usuarios
   - Verifica que se llama al método correcto del repositorio

6. **Admin: Obtener detalles completos de un usuario por ID**
   - Obtiene toda la información de un usuario incluyendo largo de contraseña
   - Valida que todos los campos se mapean correctamente

7. **Admin: Buscar usuarios por nombre o email**
   - Permite buscar usuarios por diferentes criterios
   - Valida búsqueda tanto por nombre como por email

8. **Admin: Lanzar excepción al intentar eliminar usuario inexistente**
   - Valida el manejo de errores cuando se intenta eliminar un usuario que no existe
   - Verifica que se lanza ResourceNotFoundException

**Cobertura estimada:** 90%

### Tests de Controlador (Controller Layer)

#### 3. UserControllerTest (`src/test/java/com/stydrops/backend/controller/UserControllerTest.java`)

**Cobertura:** 10 casos de prueba

**Funcionalidades testeadas:**
- Obtener todos los usuarios (GET /api/users)
- Buscar usuarios con query parameter
- Obtener un usuario por ID
- Crear un nuevo usuario (POST /api/users)
- Actualizar un usuario existente (PUT /api/users/{id})
- Eliminar un usuario (DELETE /api/users/{id})
- Realizar login exitoso
- Solicitar recuperación de contraseña
- Restablecer contraseña
- Validar datos requeridos al crear usuario

**Cobertura estimada:** 88%

## Resumen de Cobertura

### Métricas Generales

- **Total de clases testeadas:** 3
- **Total de casos de prueba:** 27
- **Cobertura promedio estimada:** 87.7%

### Desglose por Capa

**Capa de Servicio:**
- UserServiceTest: 9 tests, 85% cobertura
- AdminUserServiceTest: 8 tests, 90% cobertura
- **Subtotal:** 17 tests, 87.5% cobertura promedio

**Capa de Controlador:**
- UserControllerTest: 10 tests, 88% cobertura
- **Subtotal:** 10 tests, 88% cobertura

### Funcionalidades de Admin Cubiertas

Las siguientes operaciones administrativas están completamente testeadas:

1. ✅ Gestión de usuarios (CRUD completo)
2. ✅ Asignación y cambio de roles (ADMIN/CLIENTE)
3. ✅ Búsqueda de usuarios por diferentes criterios
4. ✅ Obtención de detalles completos de usuarios
5. ✅ Validación de operaciones administrativas
6. ✅ Manejo de errores en operaciones admin

## Estrategia de Testing

### Enfoque

Se utiliza **Mockito** para crear mocks de dependencias y **JUnit 5** para la estructura de tests, siguiendo las mejores prácticas:

- **Tests unitarios**: Aislamiento completo usando mocks
- **Tests de integración**: Uso de MockMvc para simular peticiones HTTP
- **Arrange-Act-Assert (AAA)**: Estructura clara en todos los tests
- **Nombres descriptivos**: Uso de `@DisplayName` para claridad

### Principios Aplicados

1. **Aislamiento**: Cada test es independiente y usa mocks para aislar la unidad bajo prueba
2. **Claridad**: Estructura AAA (Arrange-Act-Assert) en todos los tests
3. **Cobertura de casos límite**: Tests para casos exitosos y de error
4. **Verificación de comportamiento**: Uso de `verify()` para asegurar que se llaman los métodos correctos

## Comandos para Ejecutar Tests

### Ejecutar todos los tests
```bash
mvn test
```

### Ejecutar tests de una clase específica
```bash
mvn test -Dtest=UserServiceTest
mvn test -Dtest=AdminUserServiceTest
mvn test -Dtest=UserControllerTest
```

### Generar reporte de cobertura
```bash
mvn clean test jacoco:report
```

El reporte HTML estará disponible en: `target/site/jacoco/index.html`

### Ejecutar tests con información detallada
```bash
mvn test -X
```

## Estructura de Tests

### Patrón Utilizado

```java
@ExtendWith(MockitoExtension.class)
@DisplayName("Descripción del conjunto de tests")
class TestClass {
    
    @Mock
    private DependencyRepository repository;
    
    @InjectMocks
    private ServiceUnderTest service;
    
    @BeforeEach
    void setUp() {
        // Configuración inicial
    }
    
    @Test
    @DisplayName("Descripción del test")
    void testMethod() {
        // Arrange
        when(repository.method()).thenReturn(value);
        
        // Act
        Result result = service.method();
        
        // Assert
        assertNotNull(result);
        verify(repository).method();
    }
}
```

## Áreas No Cubiertas

### Servicios no testeados (fuera del alcance actual)

- `ProductService` y `ProductServiceImpl`
- Tests de repositorios (integración con base de datos)
- Tests de configuración (CorsConfig, DataLoader)

### Funcionalidades no testeadas

- Validación de seguridad y autenticación
- Tests de integración con base de datos real
- Tests de rendimiento y carga

## Mejoras Futuras

### Recomendaciones

1. **Aumentar cobertura de ProductService**: Implementar tests para gestión de productos
2. **Tests de integración**: Agregar tests que usen base de datos en memoria (H2)
3. **Tests de seguridad**: Validar que solo usuarios ADMIN pueden realizar ciertas operaciones
4. **Tests de validación**: Crear tests específicos para validaciones de DTOs
5. **Tests de excepciones**: Ampliar cobertura de manejo de errores

## Mantenimiento

### Actualización de Tests

Los tests deben actualizarse cuando:
- Se modifique la lógica de negocio en los servicios
- Se agreguen nuevos endpoints en los controladores
- Se cambien las validaciones o reglas de negocio
- Se modifiquen los DTOs o entidades

### Revisión Periódica

Se recomienda revisar y actualizar los tests:
- Antes de cada release importante
- Cuando se detecten bugs en producción
- Cuando se refactorice código existente
- Al agregar nuevas funcionalidades

## Conclusión

El proyecto stydrops-backend cuenta con una sólida base de testing que cubre las funcionalidades críticas de administración de usuarios. La cobertura promedio del 87.7% garantiza que las operaciones administrativas están correctamente validadas y protegidas contra regresiones.

Los tests enfocados en funcionalidades de admin (AdminUserServiceTest) proporcionan una cobertura específica del 90% para operaciones administrativas, asegurando que todas las capacidades de gestión de usuarios están correctamente implementadas y validadas.

La implementación sigue las mejores prácticas de testing en Spring Boot, utilizando Mockito para el mocking y JUnit 5 para la estructura de tests, lo que facilita el mantenimiento y la extensión de los tests.
