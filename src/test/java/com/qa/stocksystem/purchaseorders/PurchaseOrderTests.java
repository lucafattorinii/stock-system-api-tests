package com.qa.stocksystem.purchaseorders;

import com.qa.stocksystem.BaseTest;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Order;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@DisplayName("Purchase Order API Tests")
public class PurchaseOrderTests extends BaseTest {
    
    private static Long testSupplierId;
    private static Long testProductId;
    private static Long testPurchaseOrderId;
    private static String testOrderNumber;
    
    @Test
    @Order(1)
    @DisplayName("TC-PO-001: Create purchase order with valid data")
    void testCreatePurchaseOrderValid() {
        // First create a supplier
        Response supplierResponse = createTestSupplier();
        testSupplierId = supplierResponse.path("id");
        
        // Then create a product
        Response productResponse = createTestProduct();
        testProductId = productResponse.path("id");
        
        // Create purchase order
        Map<String, Object> itemRequest = Map.of(
            "productId", testProductId,
            "quantity", 10,
            "unitPrice", 99.99
        );
        
        Map<String, Object> purchaseOrderRequest = Map.of(
            "supplierId", testSupplierId,
            "items", List.of(itemRequest),
            "notes", "Test purchase order"
        );
        
        Response response = given()
                .spec(getAuthenticatedRequestSpec())
                .body(purchaseOrderRequest)
        .when()
                .post("/purchase-orders")
        .then()
                .statusCode(201)
                .body("id", notNullValue())
                .body("orderNumber", notNullValue())
                .body("supplier.id", equalTo(testSupplierId.intValue()))
                .body("totalAmount", equalTo(999.90f))
                .body("status", equalTo("PENDING"))
                .body("items.size()", equalTo(1))
                .extract();
        
        testPurchaseOrderId = response.path("id");
        testOrderNumber = response.path("orderNumber");
        
        // Verify order number format
        assertThat(testOrderNumber).startsWith("PO-");
    }
    
    @Test
    @Order(2)
    @DisplayName("TC-PO-002: Get purchase order by ID")
    void testGetPurchaseOrderById() {
        given()
                .spec(getAuthenticatedRequestSpec())
        .when()
                .get("/purchase-orders/" + testPurchaseOrderId)
        .then()
                .statusCode(200)
                .body("id", equalTo(testPurchaseOrderId.intValue()))
                .body("orderNumber", equalTo(testOrderNumber))
                .body("supplier.id", equalTo(testSupplierId.intValue()))
                .body("totalAmount", equalTo(999.90f))
                .body("status", equalTo("PENDING"));
    }
    
    @Test
    @Order(3)
    @DisplayName("TC-PO-003: Get purchase order by order number")
    void testGetPurchaseOrderByOrderNumber() {
        given()
                .spec(getAuthenticatedRequestSpec())
        .when()
                .get("/purchase-orders/order-number/" + testOrderNumber)
        .then()
                .statusCode(200)
                .body("id", equalTo(testPurchaseOrderId.intValue()))
                .body("orderNumber", equalTo(testOrderNumber))
                .body("status", equalTo("PENDING"));
    }
    
    @Test
    @Order(4)
    @DisplayName("TC-PO-004: Get all purchase orders")
    void testGetAllPurchaseOrders() {
        given()
                .spec(getAuthenticatedRequestSpec())
        .when()
                .get("/purchase-orders")
        .then()
                .statusCode(200)
                .body("size()", greaterThanOrEqualTo(1))
                .body("[0].id", notNullValue())
                .body("[0].orderNumber", notNullValue())
                .body("[0].supplier", notNullValue())
                .body("[0].items", notNullValue());
    }
    
    @Test
    @Order(5)
    @DisplayName("TC-PO-005: Get purchase orders by supplier")
    void testGetPurchaseOrdersBySupplier() {
        given()
                .spec(getAuthenticatedRequestSpec())
        .when()
                .get("/purchase-orders/supplier/" + testSupplierId)
        .then()
                .statusCode(200)
                .body("size()", greaterThanOrEqualTo(1))
                .body("[0].supplier.id", equalTo(testSupplierId.intValue()));
    }
    
    @Test
    @Order(6)
    @DisplayName("TC-PO-006: Get purchase orders by status")
    void testGetPurchaseOrdersByStatus() {
        given()
                .spec(getAuthenticatedRequestSpec())
        .when()
                .get("/purchase-orders/status/PENDING")
        .then()
                .statusCode(200)
                .body("size()", greaterThanOrEqualTo(1))
                .body("[0].status", equalTo("PENDING"));
    }
    
    @Test
    @Order(7)
    @DisplayName("TC-PO-007: Update purchase order status")
    void testUpdatePurchaseOrderStatus() {
        given()
                .spec(getAuthenticatedRequestSpec())
                .queryParam("status", "CONFIRMED")
        .when()
                .put("/purchase-orders/" + testPurchaseOrderId + "/status")
        .then()
                .statusCode(200)
                .body("id", equalTo(testPurchaseOrderId.intValue()))
                .body("status", equalTo("CONFIRMED"));
    }
    
    @Test
    @Order(8)
    @DisplayName("TC-PO-008: Update purchase order (should fail for confirmed order)")
    void testUpdatePurchaseOrderFailForConfirmed() {
        Map<String, Object> itemRequest = Map.of(
            "productId", testProductId,
            "quantity", 5,
            "unitPrice", 49.99
        );
        
        Map<String, Object> purchaseOrderRequest = Map.of(
            "supplierId", testSupplierId,
            "items", List.of(itemRequest),
            "notes", "Updated purchase order"
        );
        
        given()
                .spec(getAuthenticatedRequestSpec())
                .body(purchaseOrderRequest)
        .when()
                .put("/purchase-orders/" + testPurchaseOrderId)
        .then()
                .statusCode(400)
                .body("error", equalTo("Business Rule Violation"))
                .body("message", containsString("Only pending orders can be updated"));
    }
    
    @Test
    @Order(9)
    @DisplayName("TC-PO-009: Create purchase order without authentication")
    void testCreatePurchaseOrderWithoutAuth() {
        Map<String, Object> itemRequest = Map.of(
            "productId", testProductId,
            "quantity", 10,
            "unitPrice", 99.99
        );
        
        Map<String, Object> purchaseOrderRequest = Map.of(
            "supplierId", testSupplierId,
            "items", List.of(itemRequest)
        );
        
        given()
                .spec(getRequestSpec())
                .body(purchaseOrderRequest)
        .when()
                .post("/purchase-orders")
        .then()
                .statusCode(401);
    }
    
    @Test
    @Order(10)
    @DisplayName("TC-PO-010: Create purchase order with invalid supplier")
    void testCreatePurchaseOrderInvalidSupplier() {
        Map<String, Object> itemRequest = Map.of(
            "productId", testProductId,
            "quantity", 10,
            "unitPrice", 99.99
        );
        
        Map<String, Object> purchaseOrderRequest = Map.of(
            "supplierId", 99999L, // Non-existent supplier
            "items", List.of(itemRequest)
        );
        
        given()
                .spec(getAuthenticatedRequestSpec())
                .body(purchaseOrderRequest)
        .when()
                .post("/purchase-orders")
        .then()
                .statusCode(404)
                .body("error", equalTo("Resource Not Found"))
                .body("message", containsString("Supplier not found"));
    }
    
    @Test
    @Order(11)
    @DisplayName("TC-PO-011: Create purchase order with invalid product")
    void testCreatePurchaseOrderInvalidProduct() {
        Map<String, Object> itemRequest = Map.of(
            "productId", 99999L, // Non-existent product
            "quantity", 10,
            "unitPrice", 99.99
        );
        
        Map<String, Object> purchaseOrderRequest = Map.of(
            "supplierId", testSupplierId,
            "items", List.of(itemRequest)
        );
        
        given()
                .spec(getAuthenticatedRequestSpec())
                .body(purchaseOrderRequest)
        .when()
                .post("/purchase-orders")
        .then()
                .statusCode(404)
                .body("error", equalTo("Resource Not Found"))
                .body("message", containsString("Product not found"));
    }
    
    @Test
    @Order(12)
    @DisplayName("TC-PO-012: Create purchase order with invalid data")
    void testCreatePurchaseOrderInvalidData() {
        Map<String, Object> purchaseOrderRequest = Map.of(
            "supplierId", (Object) null, // Invalid supplier
            "items", List.of() // Empty items
        );
        
        given()
                .spec(getAuthenticatedRequestSpec())
                .body(purchaseOrderRequest)
        .when()
                .post("/purchase-orders")
        .then()
                .statusCode(400)
                .body("error", equalTo("Validation Failed"));
    }
    
    @Test
    @Order(13)
    @DisplayName("TC-PO-013: Get non-existent purchase order")
    void testGetNonExistentPurchaseOrder() {
        given()
                .spec(getAuthenticatedRequestSpec())
        .when()
                .get("/purchase-orders/99999")
        .then()
                .statusCode(404)
                .body("error", equalTo("Resource Not Found"))
                .body("message", containsString("Purchase order not found"));
    }
    
    @Test
    @Order(14)
    @DisplayName("TC-PO-014: Create new pending order for deletion test")
    void testCreateNewPendingOrder() {
        // Create another supplier and product for deletion test
        Response supplierResponse = createTestSupplier();
        Long supplierId = supplierResponse.path("id");
        
        Response productResponse = createTestProduct();
        Long productId = productResponse.path("id");
        
        Map<String, Object> itemRequest = Map.of(
            "productId", productId,
            "quantity", 5,
            "unitPrice", 25.50
        );
        
        Map<String, Object> purchaseOrderRequest = Map.of(
            "supplierId", supplierId,
            "items", List.of(itemRequest)
        );
        
        Response response = given()
                .spec(getAuthenticatedRequestSpec())
                .body(purchaseOrderRequest)
        .when()
                .post("/purchase-orders")
        .then()
                .statusCode(201)
                .extract();
        
        // Store ID for deletion test
        testPurchaseOrderId = response.path("id");
    }
    
    @Test
    @Order(15)
    @DisplayName("TC-PO-015: Delete pending purchase order")
    void testDeletePendingPurchaseOrder() {
        given()
                .spec(getAuthenticatedRequestSpec())
        .when()
                .delete("/purchase-orders/" + testPurchaseOrderId)
        .then()
                .statusCode(204);
        
        // Verify deletion
        given()
                .spec(getAuthenticatedRequestSpec())
        .when()
                .get("/purchase-orders/" + testPurchaseOrderId)
        .then()
                .statusCode(404);
    }
    
    @Test
    @DisplayName("TC-PO-016: Get overdue orders")
    void testGetOverdueOrders() {
        given()
                .spec(getAuthenticatedRequestSpec())
        .when()
                .get("/purchase-orders/overdue")
        .then()
                .statusCode(200)
                .body("$", isA(List.class));
    }
    
    // Helper methods
    private Response createTestSupplier() {
        Map<String, Object> supplierRequest = Map.of(
            "name", "Test Supplier " + System.currentTimeMillis(),
            "email", "test" + System.currentTimeMillis() + "@supplier.com",
            "phone", "123-456-7890",
            "address", "Test Address"
        );
        
        return given()
                .spec(getAuthenticatedRequestSpec())
                .body(supplierRequest)
        .when()
                .post("/suppliers")
        .then()
                .statusCode(201)
                .extract();
    }
    
    private Response createTestProduct() {
        Map<String, Object> productRequest = Map.of(
            "name", "Test Product " + System.currentTimeMillis(),
            "description", "Test product description",
            "price", 99.99,
            "stockQuantity", 100,
            "minStockLevel", 10,
            "sku", "TEST-" + System.currentTimeMillis()
        );
        
        return given()
                .spec(getAuthenticatedRequestSpec())
                .body(productRequest)
        .when()
                .post("/products")
        .then()
                .statusCode(201)
                .extract();
    }
    
    @Nested
    @DisplayName("Negative Tests")
    class NegativeTests {
        
        @Test
        @DisplayName("TC-PO-NEG-001: Invalid status transition")
        void testInvalidStatusTransition() {
            // Create a new order
            Response supplierResponse = createTestSupplier();
            Long supplierId = supplierResponse.path("id");
            
            Response productResponse = createTestProduct();
            Long productId = productResponse.path("id");
            
            Map<String, Object> itemRequest = Map.of(
                "productId", productId,
                "quantity", 10,
                "unitPrice", 99.99
            );
            
            Map<String, Object> purchaseOrderRequest = Map.of(
                "supplierId", supplierId,
                "items", List.of(itemRequest)
            );
            
            Response orderResponse = given()
                    .spec(getAuthenticatedRequestSpec())
                    .body(purchaseOrderRequest)
            .when()
                    .post("/purchase-orders")
            .then()
                    .statusCode(201)
                    .extract();
            
            Long orderId = orderResponse.path("id");
            
            // Try to set invalid status (DELIVERED directly from PENDING)
            given()
                    .spec(getAuthenticatedRequestSpec())
                    .queryParam("status", "DELIVERED")
            .when()
                    .put("/purchase-orders/" + orderId + "/status")
            .then()
                    .statusCode(400)
                    .body("error", equalTo("Business Rule Violation"))
                    .body("message", containsString("Pending orders can only be confirmed or cancelled"));
        }
    }
}
