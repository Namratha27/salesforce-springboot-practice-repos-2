package com.example.service;

import com.example.entity.Product;
import com.example.exception.GlobalExceptionHandler;
import com.example.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProductService {

    private static final Logger log = LoggerFactory.getLogger(ProductService.class);

    // Re-use the local ResourceNotFoundException (package-private in exception pkg)
    private static class NotFoundException extends RuntimeException {
        NotFoundException(String msg) { super(msg); }
    }

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public List<Product> getAllProducts() {
        log.info("Fetching all products");
        return productRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Product getProductById(Long id) {
        log.info("Fetching product id={}", id);
        return productRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Product not found id={}", id);
                    return new jakarta.persistence.EntityNotFoundException(
                            "Product not found with id: " + id);
                });
    }

    @Transactional(readOnly = true)
    public List<Product> getLowStockProducts(Integer threshold) {
        log.info("Fetching low-stock products with threshold={}", threshold);
        if (threshold == null || threshold < 0) {
            throw new IllegalArgumentException("Threshold must be a non-negative integer");
        }
        List<Product> result = productRepository.findByStockQuantityLessThanEqual(threshold);
        log.debug("Found {} low-stock products", result.size());
        return result;
    }

    @Transactional(readOnly = true)
    public List<Product> getProductsByCategory(String category) {
        log.info("Fetching products in category={}", category);
        return productRepository.findByCategoryIgnoreCase(category);
    }

    public Product createProduct(Product product) {
        log.info("Creating product: {}", product.getName());
        Product saved = productRepository.save(product);
        log.debug("Product created id={}", saved.getId());
        return saved;
    }

    public Product updateProduct(Long id, Product updated) {
        log.info("Updating product id={}", id);
        Product existing = getProductById(id);

        existing.setName(updated.getName());
        existing.setCategory(updated.getCategory());
        existing.setPrice(updated.getPrice());
        existing.setStockQuantity(updated.getStockQuantity());
        existing.setDescription(updated.getDescription());

        return productRepository.save(existing);
    }

    /**
     * Business logic: adjust stock (positive = restock, negative = sell).
     */
    public Product adjustStock(Long id, int delta) {
        log.info("Adjusting stock for product id={} by delta={}", id, delta);
        Product product = getProductById(id);
        int newStock = product.getStockQuantity() + delta;
        if (newStock < 0) {
            throw new IllegalArgumentException(
                    "Insufficient stock. Current: " + product.getStockQuantity() + ", requested delta: " + delta);
        }
        product.setStockQuantity(newStock);
        return productRepository.save(product);
    }

    public void deleteProduct(Long id) {
        log.info("Deleting product id={}", id);
        Product product = getProductById(id);
        productRepository.delete(product);
        log.debug("Product deleted id={}", id);
    }
}
