package com.example.service;

import com.example.entity.Employee;
import com.example.exception.ResourceNotFoundException;
import com.example.repository.EmployeeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.List;

@Service
@Transactional
public class EmployeeService {

    private static final Logger log = LoggerFactory.getLogger(EmployeeService.class);

    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    // ── READ ──────────────────────────────────────────────────────────────────
    public Page<Employee> getAllEmployeesByPage(int page, int size, String sortBy) {
        log.info("getAllEmployees() page={} size={} sortBy={}", page, size, sortBy);
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy));
        return employeeRepository.findAll(pageable);
    }
    @Transactional(readOnly = true)
    public List<Employee> getAllEmployees() {
        log.info("Fetching all employees");
        List<Employee> employees = employeeRepository.findAll();
        log.debug("Found {} employees", employees.size());
        return employees;
    }

    @Transactional(readOnly = true)
    public Employee getEmployeeById(Long id) {
        log.info("Fetching employee with id={}", id);
        return employeeRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Employee not found with id={}", id);
                    return new ResourceNotFoundException("Employee", "id", id);
                });
    }

    @Transactional(readOnly = true)
    public List<Employee> getEmployeesByDepartment(String department) {
        log.info("Fetching employees in department={}", department);
        List<Employee> result = employeeRepository.findByDepartmentIgnoreCase(department);
        log.debug("Found {} employees in department={}", result.size(), department);
        return result;
    }

    // ── CREATE ────────────────────────────────────────────────────────────────

    public Employee createEmployee(Employee employee) {
        log.info("Creating employee: name={}, department={}", employee.getName(), employee.getDepartment());

        if (employeeRepository.existsByEmail(employee.getEmail())) {
            log.warn("Duplicate email detected: {}", employee.getEmail());
            throw new IllegalArgumentException("Email already in use: " + employee.getEmail());
        }

        Employee saved = employeeRepository.save(employee);
        log.debug("Employee created with id={}", saved.getId());
        return saved;
    }

    // ── UPDATE ────────────────────────────────────────────────────────────────

    public Employee updateEmployee(Long id, Employee updatedEmployee) {
        log.info("Updating employee id={}", id);

        Employee existing = getEmployeeById(id);

        // Check email conflict only if changed
        if (!existing.getEmail().equalsIgnoreCase(updatedEmployee.getEmail())
                && employeeRepository.existsByEmail(updatedEmployee.getEmail())) {
            throw new IllegalArgumentException("Email already in use: " + updatedEmployee.getEmail());
        }

        existing.setName(updatedEmployee.getName());
        existing.setDepartment(updatedEmployee.getDepartment());
        existing.setEmail(updatedEmployee.getEmail());
        existing.setSalary(updatedEmployee.getSalary());

        Employee saved = employeeRepository.save(existing);
        log.debug("Employee updated: id={}", saved.getId());
        return saved;
    }

    // ── DELETE ────────────────────────────────────────────────────────────────

    public void deleteEmployee(Long id) {
        log.info("Deleting employee id={}", id);
        Employee employee = getEmployeeById(id); // throws 404 if absent
        employeeRepository.delete(employee);
        log.debug("Employee deleted: id={}", id);
    }
}
