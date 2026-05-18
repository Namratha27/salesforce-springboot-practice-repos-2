package com.example.productapi.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.productapi.entity.Product;
import com.example.productapi.exception.ResourceNotFoundException;
import com.example.productapi.repository.ProductRepository;

@Service
@Transactional
public class ProductService {

	private static final Logger log = LoggerFactory.getLogger(ProductService.class);

	private final ProductRepository productRepository;

	public ProductService(ProductRepository productRepository) {
		this.productRepository = productRepository;
	}

	@Transactional(readOnly = true)
	public Page<Product> findProducts(Pageable pageable) {
		log.info("Finding all products page={} size={} sort={}", pageable.getPageNumber(), pageable.getPageSize(),
				pageable.getSort());
		log.debug("Querying product repository for all rows");
		return productRepository.findAll(pageable);
	}

	@Transactional(readOnly = true)
	public Product findProduct(Long id) {
		log.info("Finding product id={}", id);
		return productRepository.findById(id)
			.orElseThrow(() -> new ResourceNotFoundException("Product " + id + " not found"));
	}

	@Transactional(readOnly = true)
	public Page<Product> findLowStockProducts(Integer threshold, Pageable pageable) {
		log.info("Finding low-stock products threshold={} page={} size={} sort={}", threshold, pageable.getPageNumber(),
				pageable.getPageSize(), pageable.getSort());
		log.debug("Querying products with stockQuantity <= {}", threshold);
		return productRepository.findByStockQuantityLessThanEqual(threshold, pageable);
	}

	public Product createProduct(Product product) {
		log.info("Creating product sku={} stockQuantity={}", product.getSku(), product.getStockQuantity());
		product.setId(null);
		normalize(product);
		log.debug("Saving product entity");
		return productRepository.save(product);
	}

	public Product updateProduct(Long id, Product product) {
		log.info("Updating product id={}", id);
		Product existing = findProduct(id);
		existing.setName(product.getName());
		existing.setSku(product.getSku());
		existing.setStockQuantity(product.getStockQuantity());
		existing.setPrice(product.getPrice());
		normalize(existing);
		log.debug("Persisting updated product id={}", id);
		return productRepository.save(existing);
	}

	public void deleteProduct(Long id) {
		log.info("Deleting product id={}", id);
		Product existing = findProduct(id);
		log.debug("Deleting product entity id={}", id);
		productRepository.delete(existing);
	}

	private void normalize(Product product) {
		if (product.getName() != null) {
			product.setName(product.getName().trim());
		}
		if (product.getSku() != null) {
			product.setSku(product.getSku().trim());
		}
	}
}
