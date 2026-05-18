package com.example.repository;

import com.example.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    // Derived query – filter by department (case-insensitive)
    List<Employee> findByDepartmentIgnoreCase(String department);

    // JPQL example – employees with salary above a threshold
    @Query("SELECT e FROM Employee e WHERE e.salary >= :minSalary")
    List<Employee> findBySalaryGreaterThanEqual(@Param("minSalary") Double minSalary);

    // Check for duplicate email
    boolean existsByEmail(String email);
}
