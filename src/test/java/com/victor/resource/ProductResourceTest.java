package com.victor.resource;

import com.victor.dto.ProductRequest;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.*;

import java.math.BigDecimal;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ProductResourceTest {

    private static Long createdProductId;

    @Test
    @Order(1)
    void listAll_ShouldReturn200() {
        given()
                .when().get("/api/products")
                .then()
                .statusCode(200);
    }

    @Test
    @Order(2)
    void create_ShouldReturn201() {
        var request = new ProductRequest("Notebook", "Dell Inspiron", BigDecimal.valueOf(4500));

        createdProductId = given()
                .contentType(ContentType.JSON)
                .body(request)
                .when().post("/api/products")
                .then()
                .statusCode(201)
                .body("name", equalTo("Notebook"))
                .body("price", equalTo(4500))
                .extract().jsonPath().getLong("id");
    }

    @Test
    @Order(3)
    void findById_ShouldReturn200_WhenProductExists() {
        given()
                .when().get("/api/products/" + createdProductId)
                .then()
                .statusCode(200)
                .body("id", notNullValue());
    }

    @Test
    @Order(4)
    void findById_ShouldReturn409_WhenProductNotFound() {
        given()
                .when().get("/api/products/999")
                .then()
                .statusCode(409);
    }

    @Test
    @Order(5)
    void create_ShouldReturn409_WhenNameIsBlank() {
        var request = new ProductRequest("", "Dell", BigDecimal.valueOf(4500));

        given()
                .contentType(ContentType.JSON)
                .body(request)
                .when().post("/api/products")
                .then()
                .statusCode(409);
    }

    @Test
    @Order(6)
    void create_ShouldReturn409_WhenPriceIsZero() {
        var request = new ProductRequest("Notebook", "Dell", BigDecimal.ZERO);

        given()
                .contentType(ContentType.JSON)
                .body(request)
                .when().post("/api/products")
                .then()
                .statusCode(409);
    }

    @Test
    @Order(7)
    void update_ShouldReturn200() {
        var request = new ProductRequest("Atualizado", "Desc", BigDecimal.valueOf(5000));

        given()
                .contentType(ContentType.JSON)
                .body(request)
                .when().put("/api/products/" + createdProductId)
                .then()
                .statusCode(200)
                .body("name", equalTo("Atualizado"));
    }

    @Test
    @Order(8)
    void delete_ShouldReturn204() {
        given()
                .when().delete("/api/products/" + createdProductId)
                .then()
                .statusCode(204);
    }
}
