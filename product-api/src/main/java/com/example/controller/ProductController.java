package com.example.controller;

import com.example.entity.Product;
import com.example.service.ProductService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/products")
public class ProductController {

    private static final Logger log = LoggerFactory.getLogger(ProductController.class);

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // GET /products  OR  /products?category=Electronics
    @GetMapping
    public ResponseEntity<List<Product>> getProducts(
            @RequestParam(required = false) String category) {

        log.info("GET /products category={}", category);
        List<Product> result = (category != null && !category.isBlank())
                ? productService.getProductsByCategory(category)
                : productService.getAllProducts();
        return ResponseEntity.ok(result);
    }

    // GET /products/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Product> getProduct(@PathVariable Long id) {
        log.info("GET /products/{}", id);
        return ResponseEntity.ok(productService.getProductById(id));
    }

    // GET /products/low-stock?threshold=10
    @GetMapping("/low-stock")
    public ResponseEntity<List<Product>> getLowStock(
            @RequestParam(defaultValue = "10") Integer threshold) {

        log.info("GET /products/low-stock threshold={}", threshold);
        return ResponseEntity.ok(productService.getLowStockProducts(threshold));
    }

    // POST /products
    @PostMapping
    public ResponseEntity<Product> createProduct(@Valid @RequestBody Product product) {
        log.info("POST /products");
        return ResponseEntity.status(HttpStatus.CREATED).body(productService.createProduct(product));
    }

    // PUT /products/{id}
    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(
            @PathVariable Long id, @Valid @RequestBody Product product) {

        log.info("PUT /products/{}", id);
        return ResponseEntity.ok(productService.updateProduct(id, product));
    }

    // PATCH /products/{id}/stock  { "delta": -5 }
    @PatchMapping("/{id}/stock")
    public ResponseEntity<Product> adjustStock(
            @PathVariable Long id,
            @RequestBody Map<String, Integer> body) {

        int delta = body.getOrDefault("delta", 0);
        log.info("PATCH /products/{}/stock delta={}", id, delta);
        return ResponseEntity.ok(productService.adjustStock(id, delta));
    }

    // DELETE /products/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        log.info("DELETE /products/{}", id);
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }
}
