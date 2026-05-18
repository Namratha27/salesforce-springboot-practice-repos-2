package com.example;

import com.example.entity.Customer;
import com.example.entity.Order;
import com.example.entity.OrderStatus;
import com.example.repository.CustomerRepository;
import com.example.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.stereotype.Component;

@SpringBootApplication
public class OrderApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(OrderApiApplication.class, args);
    }
}

@Component
class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final CustomerRepository customerRepo;
    private final OrderRepository orderRepo;

    DataSeeder(CustomerRepository customerRepo, OrderRepository orderRepo) {
        this.customerRepo = customerRepo;
        this.orderRepo = orderRepo;
    }

    @Override
    public void run(String... args) {
        log.info("Seeding order data...");

        Customer c1 = customerRepo.save(new Customer("Alice Johnson", "alice@example.com", "555-1234"));
        Customer c2 = customerRepo.save(new Customer("Bob Smith", "bob@example.com", "555-5678"));

        Order o1 = new Order();
        o1.setCustomer(c1);
        o1.setTotalAmount(250.00);
        o1.setStatus(OrderStatus.CREATED);
        o1.setNotes("Urgent delivery");
        orderRepo.save(o1);

        Order o2 = new Order();
        o2.setCustomer(c1);
        o2.setTotalAmount(99.99);
        o2.setStatus(OrderStatus.SHIPPED);
        orderRepo.save(o2);

        Order o3 = new Order();
        o3.setCustomer(c2);
        o3.setTotalAmount(1500.00);
        o3.setStatus(OrderStatus.DELIVERED);
        orderRepo.save(o3);

        log.info("Seeded {} customers and {} orders", customerRepo.count(), orderRepo.count());
    }
}
