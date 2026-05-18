package com.example;

import com.example.entity.Product;
import com.example.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.stereotype.Component;

@SpringBootApplication
public class ProductApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(ProductApiApplication.class, args);
    }
}

@Component
class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);
    private final ProductRepository repo;

    DataSeeder(ProductRepository repo) { this.repo = repo; }

    @Override
    public void run(String... args) {
        log.info("Seeding product data...");
        repo.save(new Product("Laptop Pro 16", "Electronics", 1299.99, 25, "High-performance laptop"));
        repo.save(new Product("Wireless Mouse", "Electronics", 29.99, 8, "Ergonomic wireless mouse"));
        repo.save(new Product("Standing Desk", "Furniture", 499.99, 3, "Height-adjustable desk"));
        repo.save(new Product("USB-C Hub", "Electronics", 49.99, 50, "7-in-1 USB-C hub"));
        repo.save(new Product("Office Chair", "Furniture", 299.99, 5, "Ergonomic office chair"));
        repo.save(new Product("Notebook Pack", "Stationery", 12.99, 2, "Pack of 3 notebooks"));
        log.info("Seeded {} products", repo.count());
    }
}
