package com.victor.service;

import com.victor.dto.ProductRequest;
import com.victor.dto.ProductResponse;
import com.victor.dto.ProductSummary;
import com.victor.exceptions.BusinessException;
import com.victor.entity.Product;
import com.victor.repository.ProductRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class ProductService {


    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    public List<ProductSummary> listAll() {
        return repository.listAll().stream()
                .map(p -> new ProductSummary(p.getId(), p.getName(), p.getPrice()))
                .toList();
    }

    public ProductResponse findById(Long id) {
        var product = repository.findByIdOptional(id)
                .orElseThrow(() -> new BusinessException("Product not found with id: " + id));
        return toResponse(product);
    }

    public ProductResponse create(ProductRequest request) {
        validate(request);

        var product = new Product();
        product.setName(request.name());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setCreatedAt(LocalDateTime.now());
        repository.persistAndFlush(product);

        return toResponse(product);
    }

    public ProductResponse update(Long id, ProductRequest request) {
        validate(request);
        var product = repository.findByIdOptional(id)
                .orElseThrow(() -> new BusinessException("Product not found with id: " + id));
        product.setName(request.name());
        product.setDescription(request.description());
        product.setPrice(request.price());
        repository.persist(product);

        return toResponse(product);
    }

    public void delete(Long id) {
        var product = repository.findByIdOptional(id)
                .orElseThrow(() -> new BusinessException("Product not found with id: " + id));
        repository.delete(product);
    }

    private void validate(ProductRequest request) {
        if (request.name() == null || request.name().isBlank()) {
            throw new BusinessException("Product name is required");
        }
        if (request.price() == null || request.price().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Product price must be greater than zero");
        }
    }

    private ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getCreatedAt()
        );
    }
}