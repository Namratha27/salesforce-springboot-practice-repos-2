package com.example;

import com.example.entity.Student;
import com.example.repository.StudentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.stereotype.Component;

@SpringBootApplication
public class StudentApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(StudentApiApplication.class, args);
    }
}

@Component
class DataSeeder implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);
    private final StudentRepository repo;

    DataSeeder(StudentRepository repo) { this.repo = repo; }

    @Override
    public void run(String... args) {
        log.info("Seeding student data...");
        repo.save(new Student("Alice Chen", "alice@uni.edu", 21, "Computer Science", 3.9));
        repo.save(new Student("Bob Martinez", "bob@uni.edu", 22, "Electrical Engineering", 3.6));
        repo.save(new Student("Carol Kim", "carol@uni.edu", 20, "Computer Science", 3.7));
        repo.save(new Student("David Nguyen", "david@uni.edu", 23, "Mathematics", 3.4));
        log.info("Seeded {} students", repo.count());
    }
}
