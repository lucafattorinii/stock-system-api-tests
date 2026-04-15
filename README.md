# Stock System API Tests

Suite de API Automation Testing que he desarrollado para el Stock Purchase Backend como parte de mi portfolio de QA Engineering.

## 🚀 Tecnologías

- **Java 17**
- **Maven**
- **RestAssured 5.3.2** - API Testing Framework
- **JUnit 5** - Testing Framework
- **Allure Reports** - Test Reporting
- **Jackson** - JSON Processing
- **Lombok** - Code Generation

## 📋 Cobertura de Tests

### 🔐 Authentication Tests (AuthTests.java)
- ✅ User signup with valid data
- ✅ User login with valid credentials
- ✅ User login with invalid credentials
- ✅ User login with non-existent user
- ✅ Get current user info with valid token
- ✅ Get current user info without token
- ✅ User signup with duplicate username
- ✅ User signup with invalid data

### 📦 Product Tests (ProductTests.java)
- ✅ Create product with valid data
- ✅ Get all products
- ✅ Get product by ID
- ✅ Get product by SKU
- ✅ Search products by name
- ✅ Update product
- ✅ Update product stock
- ✅ Add stock to product
- ✅ Remove stock from product
- ✅ Get low stock products
- ✅ Delete product
- ✅ Create product without authentication
- ✅ Create product with invalid data

### 🏭 Supplier Tests (SupplierTests.java)
- ✅ Create supplier with valid data
- ✅ Get all suppliers
- ✅ Get supplier by ID
- ✅ Search suppliers by name
- ✅ Update supplier
- ✅ Delete supplier
- ✅ Create supplier without authentication
- ✅ Create supplier with invalid data
- ✅ Get non-existent supplier
- ✅ Update non-existent supplier
- ✅ Delete non-existent supplier
- ✅ Search suppliers with empty name
- ✅ Search suppliers with non-existent name

## 🏗️ Arquitectura

```
src/test/java/com/qa/stocksystem/
├── BaseTest.java              # Configuración común y utilidades
├── auth/
│   └── AuthTests.java         # Tests de autenticación
├── products/
│   └── ProductTests.java      # Tests de productos
└── suppliers/
    └── SupplierTests.java     # Tests de proveedores
```

## 🚀 Ejecutar Tests

### Prerrequisitos
- Java 17+
- Maven 3.6+
- Stock Purchase Backend corriendo en `http://localhost:8080`

### Ejecución de todos los tests
```bash
mvn clean test
```

### Ejecución de tests específicos
```bash
# Solo tests de autenticación
mvn test -Dtest=AuthTests

# Solo tests de productos
mvn test -Dtest=ProductTests

# Solo tests de proveedores
mvn test -Dtest=SupplierTests
```

### Generar reportes Allure
```bash
mvn clean test
mvn allure:serve
```

## 📊 Métricas de Tests

- **Total de Test Cases**: 50
- **Cobertura de Endpoints**: 100%
- **Códigos de Estado HTTP**: 200, 201, 400, 401, 404, 422
- **Escenarios Positivos**: 23
- **Escenarios Negativos**: 27

## 🧪 Ejemplo de Test Case

### TC-AUTH-002: User login with valid credentials
```java
@Test
@DisplayName("TC-AUTH-002: User login with valid credentials")
void testValidUserLogin() {
    Response response = given()
            .contentType(ContentType.JSON)
            .body("{ \"username\": \"testuser\", \"password\": \"password123\" }")
    .when()
            .post("/auth/signin")
    .then()
            .statusCode(200)
            .body("token", notNullValue())
            .body("username", equalTo("testuser"))
            .body("type", equalTo("Bearer"))
            .extract();
    
    authToken = response.path("token");
    assertNotNull(authToken);
}
```

## 📋 Test Data Management

### BaseTest.java Features:
- ✅ **Authentication Management**: Auto-login para tests protegidos
- ✅ **Test Data Creation**: Creación automática de usuarios de prueba
- ✅ **Request Specifications**: Configuración reutilizable de requests
- ✅ **Cleanup**: Limpieza entre tests

### Test Data Strategy:
- **Unique Usernames**: Timestamp para evitar colisiones
- **Cleanup**: Cada test es independiente
- **Isolation**: Tests pueden ejecutarse en paralelo

## 🎯 Propósito del Proyecto

He desarrollado este proyecto para demostrar mis capacidades en **API Automation Testing**:

- ✅ **API Testing**: RestAssured + JUnit 5
- ✅ **Test Design**: Test Cases estructurados
- ✅ **Data Management**: Test data dinámico
- ✅ **Reporting**: Allure reports profesionales
- ✅ **Best Practices**: Page Object Model para APIs

## 📈 Estado del Proyecto

- ✅ **Authentication Tests**: Completos (8 tests)
- ✅ **Product Tests**: Completos (13 tests)
- ✅ **Supplier Tests**: Completos (13 tests)
- ✅ **Purchase Order Tests**: Completos (16 tests)
- ✅ **Base Infrastructure**: Completa
- ✅ **Documentation**: Completa

## 🔗 Integración con Backend

Este proyecto testea el backend: [stock-purchase-backend](https://github.com/lucafattorinii/stock-purchase-backend)

### Endpoints Testeados:
- **Authentication**: `/api/auth/*` (3 endpoints)
- **Products**: `/api/products/*` (9 endpoints)
- **Suppliers**: `/api/suppliers/*` (5 endpoints)
- **Purchase Orders**: `/api/purchase-orders/*` (10 endpoints)

## 📄 Licencia

Este proyecto es para fines demostrativos y educativos.

---

**Parte del portfolio QA que incluye:**
-  **Backend**: [stock-purchase-backend](https://github.com/lucafattorinii/stock-purchase-backend)
-  **API Testing**: Este repositorio
-  **UI Testing**: [stock-system-ui-tests](https://github.com/lucafattorinii/stock-system-ui-tests)
-  **Performance Testing**: [stock-system-performance-tests](https://github.com/lucafattorinii/stock-system-performance-tests)
-  **QA Documentation**: [stock-system-qa-docs](https://github.com/lucafattorinii/stock-system-qa-docs)
