package com.qa.stocksystem.suppliers;

import com.qa.stocksystem.BaseTest;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.MethodOrderer;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static io.restassured.http.ContentType.JSON;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("Suppliers API Tests")
public class SupplierTests extends BaseTest {
    
    private static int createdSupplierId;
    
    @BeforeEach
    void setupSupplierTests() {
        createTestUserIfNotExists();
    }
    
    @Test
    @Order(1)
    @DisplayName("TC-SUP-001: Create supplier with valid data")
    void testCreateSupplier() {
        Map<String, Object> supplierData = new HashMap<>();
        supplierData.put("name", "Test Supplier");
        supplierData.put("address", "123 Test Street, Test City");
        supplierData.put("phone", "123-456-7890");
        supplierData.put("email", "supplier@test.com");
        supplierData.put("contactPerson", "John Doe");
        supplierData.put("taxId", "1234567890");
        
        Response response = getAuthenticatedRequestSpec()
                .body(supplierData)
        .when()
                .post("/suppliers")
        .then()
                .statusCode(201)
                .body("name", equalTo("Test Supplier"))
                .body("address", equalTo("123 Test Street, Test City"))
                .body("phone", equalTo("123-456-7890"))
                .body("email", equalTo("supplier@test.com"))
                .body("contactPerson", equalTo("John Doe"))
                .body("taxId", equalTo("1234567890"))
                .body("isActive", equalTo(true))
                .extract()
                .response();
        
        // Store supplier ID for other tests
        createdSupplierId = response.path("id");
        
        // Verify ID is generated
        assertTrue(createdSupplierId > 0);
    }
    
    @Test
    @Order(2)
    @DisplayName("TC-SUP-002: Get all suppliers")
    void testGetAllSuppliers() {
        getAuthenticatedRequestSpec()
        .when()
                .get("/suppliers")
        .then()
                .statusCode(200)
                .body("$", hasSize(greaterThan(0)))
                .body("[0].id", notNullValue())
                .body("[0].name", notNullValue())
                .body("[0].email", notNullValue());
    }
    
    @Test
    @Order(3)
    @DisplayName("TC-SUP-003: Get supplier by ID")
    void testGetSupplierById() {
        getAuthenticatedRequestSpec()
        .when()
                .get("/suppliers/" + createdSupplierId)
        .then()
                .statusCode(200)
                .body("id", equalTo(createdSupplierId))
                .body("name", equalTo("Test Supplier"))
                .body("email", equalTo("supplier@test.com"));
    }
    
    @Test
    @Order(4)
    @DisplayName("TC-SUP-004: Search suppliers by name")
    void testSearchSuppliersByName() {
        getAuthenticatedRequestSpec()
        .when()
                .get("/suppliers/search?name=Test")
        .then()
                .statusCode(200)
                .body("$", hasSize(greaterThan(0)))
                .body("[0].name", containsString("Test"));
    }
    
    @Test
    @Order(5)
    @DisplayName("TC-SUP-005: Update supplier")
    void testUpdateSupplier() {
        Map<String, Object> updateData = new HashMap<>();
        updateData.put("name", "Updated Test Supplier");
        updateData.put("address", "456 Updated Street, Updated City");
        updateData.put("phone", "987-654-3210");
        updateData.put("email", "updated@supplier.com");
        updateData.put("contactPerson", "Jane Smith");
        updateData.put("taxId", "0987654321");
        
        getAuthenticatedRequestSpec()
                .body(updateData)
        .when()
                .put("/suppliers/" + createdSupplierId)
        .then()
                .statusCode(200)
                .body("id", equalTo(createdSupplierId))
                .body("name", equalTo("Updated Test Supplier"))
                .body("address", equalTo("456 Updated Street, Updated City"))
                .body("phone", equalTo("987-654-3210"))
                .body("email", equalTo("updated@supplier.com"))
                .body("contactPerson", equalTo("Jane Smith"))
                .body("taxId", equalTo("0987654321"));
    }
    
    @Test
    @Order(6)
    @DisplayName("TC-SUP-006: Delete supplier")
    void testDeleteSupplier() {
        // Create a supplier to delete
        Map<String, Object> supplierToDelete = new HashMap<>();
        supplierToDelete.put("name", "Supplier To Delete");
        supplierToDelete.put("address", "Delete Street, Delete City");
        supplierToDelete.put("phone", "111-111-1111");
        supplierToDelete.put("email", "delete@supplier.com");
        supplierToDelete.put("contactPerson", "Delete Contact");
        supplierToDelete.put("taxId", "1111111111");
        
        Response createResponse = getAuthenticatedRequestSpec()
                .body(supplierToDelete)
        .when()
                .post("/suppliers")
        .then()
                .statusCode(201)
                .extract()
                .response();
        
        int supplierIdToDelete = createResponse.path("id");
        
        // Delete the supplier
        getAuthenticatedRequestSpec()
        .when()
                .delete("/suppliers/" + supplierIdToDelete)
        .then()
                .statusCode(200);
        
        // Verify supplier is deleted
        getAuthenticatedRequestSpec()
        .when()
                .get("/suppliers/" + supplierIdToDelete)
        .then()
                .statusCode(404);
    }
    
    @Test
    @Order(7)
    @DisplayName("TC-SUP-007: Create supplier without authentication")
    void testCreateSupplierWithoutAuth() {
        Map<String, Object> supplierData = new HashMap<>();
        supplierData.put("name", "Unauthorized Supplier");
        supplierData.put("address", "No Auth Street");
        supplierData.put("phone", "000-000-0000");
        supplierData.put("email", "noauth@supplier.com");
        supplierData.put("contactPerson", "No Auth");
        supplierData.put("taxId", "0000000000");
        
        given()
                .contentType(JSON)
                .body(supplierData)
        .when()
                .post("/suppliers")
        .then()
                .statusCode(401);
    }
    
    @Test
    @Order(8)
    @DisplayName("TC-SUP-008: Create supplier with invalid data")
    void testCreateSupplierWithInvalidData() {
        Map<String, Object> invalidSupplier = new HashMap<>();
        invalidSupplier.put("name", ""); // Empty name
        invalidSupplier.put("address", "Invalid Address");
        invalidSupplier.put("phone", "invalid-phone"); // Invalid phone format
        invalidSupplier.put("email", "invalid-email"); // Invalid email format
        invalidSupplier.put("contactPerson", "Invalid Contact");
        invalidSupplier.put("taxId", "invalid-tax");
        
        getAuthenticatedRequestSpec()
                .body(invalidSupplier)
        .when()
                .post("/suppliers")
        .then()
                .statusCode(400); // Should return validation error
    }
    
    @Test
    @Order(9)
    @DisplayName("TC-SUP-009: Get non-existent supplier")
    void testGetNonExistentSupplier() {
        getAuthenticatedRequestSpec()
        .when()
                .get("/suppliers/99999")
        .then()
                .statusCode(404);
    }
    
    @Test
    @Order(10)
    @DisplayName("TC-SUP-010: Update non-existent supplier")
    void testUpdateNonExistentSupplier() {
        Map<String, Object> updateData = new HashMap<>();
        updateData.put("name", "Non-existent Update");
        updateData.put("address", "Update Address");
        updateData.put("phone", "111-111-1111");
        updateData.put("email", "update@test.com");
        updateData.put("contactPerson", "Update Contact");
        updateData.put("taxId", "1111111111");
        
        getAuthenticatedRequestSpec()
                .body(updateData)
        .when()
                .put("/suppliers/99999")
        .then()
                .statusCode(404);
    }
    
    @Test
    @Order(11)
    @DisplayName("TC-SUP-011: Delete non-existent supplier")
    void testDeleteNonExistentSupplier() {
        getAuthenticatedRequestSpec()
        .when()
                .delete("/suppliers/99999")
        .then()
                .statusCode(404);
    }
    
    @Test
    @Order(12)
    @DisplayName("TC-SUP-012: Search suppliers with empty name")
    void testSearchSuppliersWithEmptyName() {
        getAuthenticatedRequestSpec()
        .when()
                .get("/suppliers/search?name=")
        .then()
                .statusCode(400); // Should return validation error for empty name
    }
    
    @Test
    @Order(13)
    @DisplayName("TC-SUP-013: Search suppliers with non-existent name")
    void testSearchSuppliersWithNonExistentName() {
        getAuthenticatedRequestSpec()
        .when()
                .get("/suppliers/search?name=NonExistentSupplier")
        .then()
                .statusCode(200)
                .body("$", hasSize(0)); // Should return empty list
    }
}
