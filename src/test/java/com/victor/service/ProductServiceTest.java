package com.victor.service;

import com.victor.dto.ProductRequest;
import com.victor.dto.ProductResponse;
import com.victor.dto.ProductSummary;
import com.victor.entity.Product;
import com.victor.exceptions.BusinessException;
import io.quarkus.test.TestTransaction;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ProductServiceTest {

    @Inject
    ProductService service;

    @Inject
    EntityManager em;

    private Product createProduct(String name, String description, BigDecimal price) {
        var p = new Product();
        p.setName(name);
        p.setDescription(description);
        p.setPrice(price);
        p.setCreatedAt(LocalDateTime.now());
        return p;
    }

    @BeforeEach
    @TestTransaction
    void setUp() {
        em.createQuery("DELETE FROM Product").executeUpdate();
        em.flush();
        em.clear();
    }

    @Test
    @Order(1)
    @TestTransaction
    void listAll_ShouldReturnListOfProductSummary() {
        em.persist(createProduct("Notebook", "Dell", BigDecimal.valueOf(4500)));
        em.persist(createProduct("Mouse", "Logitech", BigDecimal.valueOf(350)));

        List<ProductSummary> result = service.listAll();

        assertEquals(2, result.size());
        assertEquals("Notebook", result.get(0).name());
        assertEquals("Mouse", result.get(1).name());
    }

    @Test
    @Order(2)
    @TestTransaction
    void findById_ShouldReturnProductResponse_WhenProductExists() {
        var product = createProduct("Notebook", "Dell", BigDecimal.valueOf(4500));
        em.persist(product);
        em.flush();

        ProductResponse result = service.findById(product.getId());

        assertNotNull(result);
        assertEquals("Notebook", result.name());
        assertEquals(BigDecimal.valueOf(4500), result.price());
    }

    @Test
    @Order(3)
    @TestTransaction
    void findById_ShouldThrowBusinessException_WhenProductNotFound() {
        var exception = assertThrows(BusinessException.class,
                () -> service.findById(999L));
        assertTrue(exception.getMessage().contains("Product not found"));
    }

    @Test
    @Order(4)
    @TestTransaction
    void create_ShouldPersistAndReturnProductResponse() {
        var request = new ProductRequest("Notebook", "Dell Inspiron", BigDecimal.valueOf(4500));

        ProductResponse result = service.create(request);

        assertNotNull(result.id());
        assertEquals("Notebook", result.name());
        assertEquals(BigDecimal.valueOf(4500), result.price());
        assertNotNull(result.createdAt());
    }

    @Test
    @Order(5)
    @TestTransaction
    void create_ShouldThrowException_WhenNameIsBlank() {
        var request = new ProductRequest("", "Dell", BigDecimal.valueOf(4500));

        var exception = assertThrows(BusinessException.class,
                () -> service.create(request));
        assertEquals("Product name is required", exception.getMessage());
    }

    @Test
    @Order(6)
    @TestTransaction
    void create_ShouldThrowException_WhenPriceIsNotPositive() {
        var requestZero = new ProductRequest("Notebook", "Dell", BigDecimal.ZERO);
        var requestNegative = new ProductRequest("Notebook", "Dell", BigDecimal.valueOf(-10));

        assertThrows(BusinessException.class, () -> service.create(requestZero));
        assertThrows(BusinessException.class, () -> service.create(requestNegative));
    }

    @Test
    @Order(7)
    @TestTransaction
    void update_ShouldModifyAndReturnUpdatedProduct() {
        var product = createProduct("Notebook", "Dell", BigDecimal.valueOf(4500));
        em.persist(product);
        em.flush();
        var request = new ProductRequest("Notebook Atualizado", "Dell Inspiron", BigDecimal.valueOf(5000));

        ProductResponse result = service.update(product.getId(), request);

        assertEquals("Notebook Atualizado", result.name());
        assertEquals(BigDecimal.valueOf(5000), result.price());
    }

    @Test
    @Order(8)
    @TestTransaction
    void update_ShouldThrowException_WhenProductNotFound() {
        var request = new ProductRequest("Teste", "Desc", BigDecimal.TEN);

        assertThrows(BusinessException.class, () -> service.update(999L, request));
    }

    @Test
    @Order(9)
    @TestTransaction
    void delete_ShouldRemoveProduct_WhenProductExists() {
        var product = createProduct("Notebook", "Dell", BigDecimal.valueOf(4500));
        em.persist(product);
        em.flush();

        service.delete(product.getId());

        assertThrows(BusinessException.class, () -> service.findById(product.getId()));
    }

    @Test
    @Order(10)
    @TestTransaction
    void delete_ShouldThrowException_WhenProductNotFound() {
        assertThrows(BusinessException.class, () -> service.delete(999L));
    }
}
