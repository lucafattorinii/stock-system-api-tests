package com.qa.stocksystem.products;

import com.qa.stocksystem.BaseTest;
import static io.restassured.http.ContentType.JSON;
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
@DisplayName("Products API Tests")
public class ProductTests extends BaseTest {
    
    private static int createdProductId;
    private static String createdProductSku;
    
    @BeforeEach
    void setupProductTests() {
        createTestUserIfNotExists();
    }
    
    @Test
    @Order(1)
    @DisplayName("TC-PROD-001: Create product with valid data")
    void testCreateProduct() {
        String uniqueSku = "TEST-" + System.currentTimeMillis();
        
        Map<String, Object> productData = new HashMap<>();
        productData.put("name", "Test Product");
        productData.put("description", "Test product description");
        productData.put("price", 99.99);
        productData.put("stockQuantity", 50);
        productData.put("minStockLevel", 10);
        productData.put("sku", uniqueSku);
        
        Response response = getAuthenticatedRequestSpec()
                .body(productData)
        .when()
                .post("/products")
        .then()
                .statusCode(201)
                .body("name", equalTo("Test Product"))
                .body("description", equalTo("Test product description"))
                .body("price", equalTo(99.99f))
                .body("stockQuantity", equalTo(50))
                .body("minStockLevel", equalTo(10))
                .body("sku", equalTo(uniqueSku))
                .body("isActive", equalTo(true))
                .extract()
                .response();
        
        // Store product ID and SKU for other tests
        createdProductId = response.path("id");
        createdProductSku = uniqueSku;
        
        // Verify ID is generated
        assertTrue(createdProductId > 0);
    }
    
    @Test
    @Order(2)
    @DisplayName("TC-PROD-002: Get all products")
    void testGetAllProducts() {
        getAuthenticatedRequestSpec()
        .when()
                .get("/products")
        .then()
                .statusCode(200)
                .body("$", hasSize(greaterThan(0)))
                .body("[0].id", notNullValue())
                .body("[0].name", notNullValue())
                .body("[0].price", greaterThan(0f));
    }
    
    @Test
    @Order(3)
    @DisplayName("TC-PROD-003: Get product by ID")
    void testGetProductById() {
        getAuthenticatedRequestSpec()
        .when()
                .get("/products/" + createdProductId)
        .then()
                .statusCode(200)
                .body("id", equalTo(createdProductId))
                .body("sku", equalTo(createdProductSku))
                .body("name", equalTo("Test Product"));
    }
    
    @Test
    @Order(4)
    @DisplayName("TC-PROD-004: Get product by SKU")
    void testGetProductBySku() {
        getAuthenticatedRequestSpec()
        .when()
                .get("/products/sku/" + createdProductSku)
        .then()
                .statusCode(200)
                .body("sku", equalTo(createdProductSku))
                .body("name", equalTo("Test Product"))
                .body("price", equalTo(99.99f));
    }
    
    @Test
    @Order(5)
    @DisplayName("TC-PROD-005: Search products by name")
    void testSearchProductsByName() {
        getAuthenticatedRequestSpec()
        .when()
                .get("/products/search?name=Test")
        .then()
                .statusCode(200)
                .body("$", hasSize(greaterThan(0)))
                .body("[0].name", containsString("Test"));
    }
    
    @Test
    @Order(6)
    @DisplayName("TC-PROD-006: Update product")
    void testUpdateProduct() {
        Map<String, Object> updateData = new HashMap<>();
        updateData.put("name", "Updated Test Product");
        updateData.put("description", "Updated description");
        updateData.put("price", 149.99);
        updateData.put("stockQuantity", 75);
        updateData.put("minStockLevel", 15);
        
        getAuthenticatedRequestSpec()
                .body(updateData)
        .when()
                .put("/products/" + createdProductId)
        .then()
                .statusCode(200)
                .body("id", equalTo(createdProductId))
                .body("name", equalTo("Updated Test Product"))
                .body("description", equalTo("Updated description"))
                .body("price", equalTo(149.99f))
                .body("stockQuantity", equalTo(75))
                .body("minStockLevel", equalTo(15));
    }
    
    @Test
    @Order(7)
    @DisplayName("TC-PROD-007: Update product stock")
    void testUpdateProductStock() {
        Map<String, Object> stockData = new HashMap<>();
        stockData.put("stockQuantity", 100);
        
        getAuthenticatedRequestSpec()
                .body(stockData)
        .when()
                .put("/products/" + createdProductId + "/stock")
        .then()
                .statusCode(200)
                .body("id", equalTo(createdProductId))
                .body("stockQuantity", equalTo(100));
    }
    
    @Test
    @Order(8)
    @DisplayName("TC-PROD-008: Add stock to product")
    void testAddStockToProduct() {
        Map<String, Object> addStockData = new HashMap<>();
        addStockData.put("quantity", 25);
        
        getAuthenticatedRequestSpec()
                .body(addStockData)
        .when()
                .post("/products/" + createdProductId + "/stock/add")
        .then()
                .statusCode(200)
                .body("stockQuantity", equalTo(125)); // 100 + 25
    }
    
    @Test
    @Order(9)
    @DisplayName("TC-PROD-009: Remove stock from product")
    void testRemoveStockFromProduct() {
        Map<String, Object> removeStockData = new HashMap<>();
        removeStockData.put("quantity", 25);
        
        getAuthenticatedRequestSpec()
                .body(removeStockData)
        .when()
                .post("/products/" + createdProductId + "/stock/remove")
        .then()
                .statusCode(200)
                .body("stockQuantity", equalTo(100)); // 125 - 25
    }
    
    @Test
    @Order(10)
    @DisplayName("TC-PROD-010: Get low stock products")
    void testGetLowStockProducts() {
        // Create a product with low stock
        Map<String, Object> lowStockProduct = new HashMap<>();
        lowStockProduct.put("name", "Low Stock Product");
        lowStockProduct.put("description", "Product with low stock");
        lowStockProduct.put("price", 29.99);
        lowStockProduct.put("stockQuantity", 5);
        lowStockProduct.put("minStockLevel", 10);
        lowStockProduct.put("sku", "LOW-STOCK-" + System.currentTimeMillis());
        
        getAuthenticatedRequestSpec()
                .body(lowStockProduct)
        .when()
                .post("/products")
        .then()
                .statusCode(201);
        
        // Get low stock products
        getAuthenticatedRequestSpec()
        .when()
                .get("/products/low-stock")
        .then()
                .statusCode(200)
                .body("$", hasSize(greaterThan(0)))
                .body("[0].stockQuantity", lessThan("[0].minStockLevel"));
    }
    
    @Test
    @Order(11)
    @DisplayName("TC-PROD-011: Delete product")
    void testDeleteProduct() {
        // Create a product to delete
        Map<String, Object> productToDelete = new HashMap<>();
        productToDelete.put("name", "Product To Delete");
        productToDelete.put("description", "This product will be deleted");
        productToDelete.put("price", 19.99);
        productToDelete.put("stockQuantity", 10);
        productToDelete.put("minStockLevel", 5);
        productToDelete.put("sku", "DELETE-" + System.currentTimeMillis());
        
        Response createResponse = getAuthenticatedRequestSpec()
                .body(productToDelete)
        .when()
                .post("/products")
        .then()
                .statusCode(201)
                .extract()
                .response();
        
        int productIdToDelete = createResponse.path("id");
        
        // Delete the product
        getAuthenticatedRequestSpec()
        .when()
                .delete("/products/" + productIdToDelete)
        .then()
                .statusCode(200);
        
        // Verify product is deleted
        getAuthenticatedRequestSpec()
        .when()
                .get("/products/" + productIdToDelete)
        .then()
                .statusCode(404);
    }
    
    @Test
    @Order(12)
    @DisplayName("TC-PROD-012: Create product without authentication")
    void testCreateProductWithoutAuth() {
        Map<String, Object> productData = new HashMap<>();
        productData.put("name", "Unauthorized Product");
        productData.put("description", "This should fail");
        productData.put("price", 99.99);
        productData.put("stockQuantity", 50);
        productData.put("minStockLevel", 10);
        productData.put("sku", "UNAUTH-" + System.currentTimeMillis());
        
        given()
                .contentType(JSON)
                .body(productData)
        .when()
                .post("/products")
        .then()
                .statusCode(401);
    }
    
    @Test
    @Order(13)
    @DisplayName("TC-PROD-013: Create product with invalid data")
    void testCreateProductWithInvalidData() {
        Map<String, Object> invalidProduct = new HashMap<>();
        invalidProduct.put("name", ""); // Empty name
        invalidProduct.put("description", "Invalid product");
        invalidProduct.put("price", -10.0); // Negative price
        invalidProduct.put("stockQuantity", -5); // Negative stock
        invalidProduct.put("minStockLevel", 10);
        invalidProduct.put("sku", "INVALID-" + System.currentTimeMillis());
        
        getAuthenticatedRequestSpec()
                .body(invalidProduct)
        .when()
                .post("/products")
        .then()
                .statusCode(400); // Should return validation error
    }
}
