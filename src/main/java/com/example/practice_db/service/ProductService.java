package com.example.practice_db.service;

import com.example.practice_db.entity.Product;
import com.example.practice_db.repository.ProductRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public boolean validateProductIds(List<Long> productIds) {
        try {
            return productIds.stream()
                    .allMatch(id -> productRepository.existsById(id));
        } catch (Exception exception) {
            System.err.println("Error validating product IDs: " + exception.getMessage());
            return false;
        }
    }

    public List<Product> findByNameContaining(String name) {
        try {
            // Поскольку у нас нет метода findByNameContaining, используем фильтрацию
            return productRepository.findAll().stream()
                    .filter(product -> product.getName().toLowerCase().contains(name.toLowerCase()))
                    .toList();
        } catch (Exception exception) {
            System.err.println("Error searching products by name: " + exception.getMessage());
            return List.of();
        }
    }

    public List<Product> findAll() {
        try {
            return productRepository.findAll();
        } catch (Exception exception) {
            System.err.println("Error fetching all products: " + exception.getMessage());
            return List.of();
        }
    }

    public Product findById(Long id) {
        try {
            return productRepository.findById(id).orElse(null);
        } catch (Exception exception) {
            System.err.println("Error finding product by id: " + exception.getMessage());
            return null;
        }
    }

    public Product findBySku(String sku) {
        try {
            return productRepository.findBySku(sku).orElse(null);
        } catch (Exception exception) {
            System.err.println("Error finding product by SKU: " + exception.getMessage());
            return null;
        }
    }

    public List<Product> findByCategory(String category) {
        try {
            return productRepository.findByCategory(category);
        } catch (Exception exception) {
            System.err.println("Error finding products by category: " + exception.getMessage());
            return List.of();
        }
    }

    public List<Product> findAvailableProducts() {
        try {
            return productRepository.findByIsAvailableTrue();
        } catch (Exception exception) {
            System.err.println("Error finding available products: " + exception.getMessage());
            return List.of();
        }
    }

    public Product create(Product product) {
        try {
            // Проверяем, существует ли продукт с таким SKU
            if (product.getSku() != null && productRepository.findBySku(product.getSku()).isPresent()) {
                return null;
            }

            // Устанавливаем значения по умолчанию
            if (product.getStockQuantity() == null) {
                product.setStockQuantity(0);
            }

            if (product.getIsAvailable() == null) {
                product.setIsAvailable(true);
            }

            return productRepository.save(product);

        } catch (Exception exception) {
            System.err.println("Error creating product: " + exception.getMessage());
            return null;
        }
    }

    public Product delete(Long id) {
        try {
            Optional<Product> optionalProduct = productRepository.findById(id);
            if (optionalProduct.isEmpty()) {
                return null;
            }

            Product product = optionalProduct.get();
            productRepository.deleteById(id);
            return product;

        } catch (Exception exception) {
            System.err.println("Error deleting product: " + exception.getMessage());
            return null;
        }
    }

    @Transactional
    public Product update(Long id, Product productDetails) {
        try {
            Product product = productRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));

            // Обновляем поля, если они предоставлены
            if (productDetails.getName() != null) {
                product.setName(productDetails.getName());
            }

            if (productDetails.getDescription() != null) {
                product.setDescription(productDetails.getDescription());
            }

            if (productDetails.getPrice() != null && productDetails.getPrice().compareTo(BigDecimal.ZERO) > 0) {
                product.setPrice(productDetails.getPrice());
            }

            if (productDetails.getSku() != null) {
                // Проверяем, не используется ли SKU другим продуктом
                Optional<Product> existingProduct = productRepository.findBySku(productDetails.getSku());
                if (existingProduct.isPresent() && !existingProduct.get().getId().equals(id)) {
                    throw new RuntimeException("SKU already exists: " + productDetails.getSku());
                }
                product.setSku(productDetails.getSku());
            }

            if (productDetails.getStockQuantity() != null) {
                product.setStockQuantity(productDetails.getStockQuantity());
            }

            if (productDetails.getCategory() != null) {
                product.setCategory(productDetails.getCategory());
            }

            if (productDetails.getIsAvailable() != null) {
                product.setIsAvailable(productDetails.getIsAvailable());
            }

            return productRepository.save(product);

        } catch (Exception exception) {
            System.err.println("Error updating product: " + exception.getMessage());
            return null;
        }
    }

    public boolean checkStockAvailability(Long productId, Integer requestedQuantity) {
        try {
            Product product = productRepository.findById(productId).orElse(null);
            if (product == null) {
                return false;
            }

            return product.getStockQuantity() >= requestedQuantity
                    && Boolean.TRUE.equals(product.getIsAvailable());

        } catch (Exception exception) {
            System.err.println("Error checking stock availability: " + exception.getMessage());
            return false;
        }
    }

    @Transactional
    public boolean updateStockQuantity(Long productId, Integer quantityChange) {
        try {
            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new RuntimeException("Product not found with id: " + productId));

            int newQuantity = product.getStockQuantity() + quantityChange;
            if (newQuantity < 0) {
                throw new RuntimeException("Insufficient stock for product: " + productId);
            }

            product.setStockQuantity(newQuantity);
            productRepository.save(product);
            return true;

        } catch (Exception exception) {
            System.err.println("Error updating stock quantity: " + exception.getMessage());
            return false;
        }
    }
}
