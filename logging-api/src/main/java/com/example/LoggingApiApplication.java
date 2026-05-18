package com.example;

import com.example.entity.Employee;
import com.example.repository.EmployeeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.stereotype.Component;

@SpringBootApplication
public class LoggingApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(LoggingApiApplication.class, args);
    }
}

@Component
class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);
    private final EmployeeRepository repo;

    DataSeeder(EmployeeRepository repo) { this.repo = repo; }

    @Override
    public void run(String... args) {
        log.info("DataSeeder: starting seed operation");
        repo.save(new Employee("Alice Johnson", "IT", "alice@example.com", 95000.0));
        repo.save(new Employee("Bob Smith", "IT", "bob@example.com", 88000.0));
        repo.save(new Employee("Carol White", "HR", "carol@example.com", 72000.0));
        log.info("DataSeeder: seeded {} employees", repo.count());
        log.debug("DataSeeder: H2 DB ready at http://localhost:8084/h2-console");
    }
}
