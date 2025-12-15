package com.example.practice_db.controller;

import com.example.practice_db.dto.ProductDto;
import com.example.practice_db.entity.Product;
import com.example.practice_db.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping(path = "api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping("/validate")
    public ResponseEntity<Map<String, Object>> validateProducts(@RequestBody List<Long> productIds) {
        boolean allExist = productService.validateProductIds(productIds);

        if (!allExist) {
            Map<String, Object> response = createResponse(
                    HttpStatus.NOT_FOUND.value(),
                    List.of("Some products not found"),
                    false
            );
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        Map<String, Object> response = createResponse(
                HttpStatus.OK.value(),
                List.of(),
                true
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping(path = "/search/{name}")
    public ResponseEntity<Map<String, Object>> findByName(@PathVariable String name) {
        List<Product> products = productService.findByNameContaining(name);
        Map<String, Object> response = createResponse(
                HttpStatus.OK.value(),
                products.isEmpty() ? List.of("No products found") : List.of(),
                products
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> findAll() {
        List<Product> products = productService.findAll();
        return ResponseEntity.ok(createResponse(HttpStatus.OK.value(), List.of(), products));
    }

    @GetMapping(path = "{id}")
    public ResponseEntity<Map<String, Object>> findById(@PathVariable Long id) {
        Product product = productService.findById(id);
        if (product == null) {
            Map<String, Object> response = createResponse(
                    HttpStatus.NOT_FOUND.value(),
                    List.of("Product not found with id: " + id),
                    null
            );
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
        return ResponseEntity.ok(createResponse(HttpStatus.OK.value(), List.of(), product));
    }

    @GetMapping(path = "/sku/{sku}")
    public ResponseEntity<Map<String, Object>> findBySku(@PathVariable String sku) {
        Product product = productService.findBySku(sku);
        if (product == null) {
            Map<String, Object> response = createResponse(
                    HttpStatus.NOT_FOUND.value(),
                    List.of("Product not found with SKU: " + sku),
                    null
            );
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
        return ResponseEntity.ok(createResponse(HttpStatus.OK.value(), List.of(), product));
    }

    @GetMapping(path = "/category/{category}")
    public ResponseEntity<Map<String, Object>> findByCategory(@PathVariable String category) {
        List<Product> products = productService.findByCategory(category);
        Map<String, Object> response = createResponse(
                HttpStatus.OK.value(),
                products.isEmpty() ? List.of("No products found in category: " + category) : List.of(),
                products
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping(path = "/available")
    public ResponseEntity<Map<String, Object>> findAvailableProducts() {
        List<Product> products = productService.findAvailableProducts();
        return ResponseEntity.ok(createResponse(HttpStatus.OK.value(), List.of(), products));
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> create(@Valid @RequestBody ProductDto productDto) {
        // Convert ProductDto to Product entity
        Product product = Product.builder()
                .name(productDto.getName())
                .description(productDto.getDescription())
                .price(productDto.getPrice())
                .sku(productDto.getSku())
                .stockQuantity(productDto.getStockQuantity())
                .category(productDto.getCategory())
                .isAvailable(productDto.getIsAvailable())
                .build();

        Product createdProduct = productService.create(product);
        if (createdProduct == null) {
            Map<String, Object> response = createResponse(
                    HttpStatus.BAD_REQUEST.value(),
                    List.of("Product with this SKU already exists"),
                    null
            );
            return ResponseEntity.badRequest().body(response);
        }

        Map<String, Object> response = createResponse(
                HttpStatus.CREATED.value(),
                List.of(),
                createdProduct
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping(path = "{id}")
    public ResponseEntity<Map<String, Object>> delete(@PathVariable(name = "id") Long id) {
        Product product = productService.findById(id);
        if (product == null) {
            Map<String, Object> response = createResponse(
                    HttpStatus.NOT_FOUND.value(),
                    List.of("Product not found with id: " + id),
                    null
            );
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        Product deletedProduct = productService.delete(id);
        return ResponseEntity.ok(createResponse(HttpStatus.OK.value(), List.of(), deletedProduct));
    }

    @PutMapping(path = "{id}")
    public ResponseEntity<Map<String, Object>> update(
            @PathVariable Long id,
            @Valid @RequestBody ProductDto productDto
    ) {
        Product existingProduct = productService.findById(id);
        if (existingProduct == null) {
            Map<String, Object> response = createResponse(
                    HttpStatus.NOT_FOUND.value(),
                    List.of("Product not found with id: " + id),
                    null
            );
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        // Convert ProductDto to Product entity for update
        Product productDetails = Product.builder()
                .name(productDto.getName())
                .description(productDto.getDescription())
                .price(productDto.getPrice())
                .sku(productDto.getSku())
                .stockQuantity(productDto.getStockQuantity())
                .category(productDto.getCategory())
                .isAvailable(productDto.getIsAvailable())
                .build();

        Product updatedProduct = productService.update(id, productDetails);
        if (updatedProduct == null) {
            Map<String, Object> response = createResponse(
                    HttpStatus.BAD_REQUEST.value(),
                    List.of("Failed to update product"),
                    null
            );
            return ResponseEntity.badRequest().body(response);
        }

        return ResponseEntity.ok(createResponse(HttpStatus.OK.value(), List.of(), updatedProduct));
    }

    @PostMapping(path = "/{id}/check-stock")
    public ResponseEntity<Map<String, Object>> checkStock(
            @PathVariable Long id,
            @RequestBody Map<String, Integer> request
    ) {
        Integer requestedQuantity = request.get("quantity");
        if (requestedQuantity == null) {
            Map<String, Object> response = createResponse(
                    HttpStatus.BAD_REQUEST.value(),
                    List.of("Quantity is required"),
                    null
            );
            return ResponseEntity.badRequest().body(response);
        }

        boolean isAvailable = productService.checkStockAvailability(id, requestedQuantity);
        Map<String, Object> response = createResponse(
                HttpStatus.OK.value(),
                List.of(),
                Map.of("isAvailable", isAvailable)
        );
        return ResponseEntity.ok(response);
    }

    private Map<String, Object> createResponse(int status, List<String> errors, Object data) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("status", status);
        response.put("errors", errors);
        response.put("data", data);
        return response;
    }
}