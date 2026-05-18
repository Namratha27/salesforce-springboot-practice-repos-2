package com.example;

import com.example.entity.Employee;
import com.example.repository.EmployeeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final EmployeeRepository employeeRepository;

    public DataSeeder(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @Override
    public void run(String... args) {
        log.info("Seeding initial employee data...");

        employeeRepository.save(new Employee("Alice Johnson", "IT", "alice@example.com", 95000.0));
        employeeRepository.save(new Employee("Bob Smith", "IT", "bob@example.com", 88000.0));
        employeeRepository.save(new Employee("Carol White", "HR", "carol@example.com", 72000.0));
        employeeRepository.save(new Employee("David Brown", "Finance", "david@example.com", 105000.0));
        employeeRepository.save(new Employee("Eve Davis", "HR", "eve@example.com", 68000.0));

        log.info("Seeded {} employees successfully", employeeRepository.count());
    }
}
