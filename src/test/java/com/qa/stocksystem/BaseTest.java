package com.qa.stocksystem;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;

import static io.restassured.RestAssured.given;
import static io.restassured.http.ContentType.JSON;
import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.equalTo;

/**
 * Base class for API tests
 * Contains common setup and configuration for all test classes
 */
public abstract class BaseTest {
    
    protected static final String BASE_URL = "http://localhost:8080";
    protected static final String API_BASE = "/api";
    
    // Test data
    protected static final String TEST_USER = "testuser";
    protected static final String TEST_PASSWORD = "password123";
    protected static final String TEST_EMAIL = "test@example.com";
    
    protected String authToken;
    
    @BeforeAll
    static void setupClass() {
        RestAssured.baseURI = BASE_URL;
        RestAssured.basePath = API_BASE;
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }
    
    @BeforeEach
    void setupTest() {
        // Reset authentication before each test
        authToken = null;
    }
    
    protected RequestSpecification getRequestSpec() {
        return given()
                .contentType(JSON)
                .accept(JSON);
    }
    
    protected RequestSpecification getAuthenticatedRequestSpec() {
        if (authToken == null) {
            authToken = authenticateAndGetToken();
        }
        return getRequestSpec()
                .header("Authorization", "Bearer " + authToken);
    }
    
    private String authenticateAndGetToken() {
        // Login and get token
        return given()
                .contentType(JSON)
                .body("{ \"username\": \"" + TEST_USER + "\", \"password\": \"" + TEST_PASSWORD + "\" }")
        .when()
                .post("/auth/signin")
        .then()
                .statusCode(200)
                .extract()
                .path("token");
    }
    
    protected void createTestUserIfNotExists() {
        // Try to create test user, but don't fail if it already exists
        // Since the backend requires authentication, we'll skip this step
        // and assume the test user exists or handle it in individual tests
    }
}
