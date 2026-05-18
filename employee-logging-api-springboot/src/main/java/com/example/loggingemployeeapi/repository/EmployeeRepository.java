package com.example.loggingemployeeapi.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.loggingemployeeapi.entity.Employee;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

	Page<Employee> findByDepartmentIgnoreCase(String department, Pageable pageable);
}
