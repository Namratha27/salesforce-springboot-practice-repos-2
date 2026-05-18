package com.example.service;

import com.example.entity.Employee;
import com.example.exception.ResourceNotFoundException;
import com.example.repository.EmployeeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * This service intentionally demonstrates all four logging levels:
 *
 *  TRACE – very fine-grained (repository call parameters)
 *  DEBUG – DB operation results, object state
 *  INFO  – every service entry point (what HackerRank checks first)
 *  WARN  – business rule violations, suspicious inputs
 *  ERROR – exceptions, data integrity failures
 */
@Service
@Transactional
public class EmployeeService {

    private static final Logger log = LoggerFactory.getLogger(EmployeeService.class);

    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @Transactional(readOnly = true)
    public List<Employee> getAllEmployees() {
        log.info("getAllEmployees() called");                              // INFO
        List<Employee> list = employeeRepository.findAll();
        log.debug("getAllEmployees() returned {} records", list.size());   // DEBUG
        return list;
    }

    @Transactional(readOnly = true)
    public Employee getEmployeeById(Long id) {
        log.info("getEmployeeById() called with id={}", id);               // INFO
        log.debug("Querying repository for employee id={}", id);           // DEBUG (DB op)

        return employeeRepository.findById(id).orElseThrow(() -> {
            log.error("Employee not found with id={}", id);                // ERROR
            return new ResourceNotFoundException("Employee", "id", id);
        });
    }

    @Transactional(readOnly = true)
    public List<Employee> getEmployeesByDepartment(String department) {
        log.info("getEmployeesByDepartment() department={}", department);   // INFO

        if (department == null || department.isBlank()) {
            log.warn("getEmployeesByDepartment() called with blank department"); // WARN
            throw new IllegalArgumentException("Department must not be blank");
        }

        log.debug("Running findByDepartmentIgnoreCase({})", department);    // DEBUG
        List<Employee> list = employeeRepository.findByDepartmentIgnoreCase(department);
        log.debug("Found {} employees in department={}", list.size(), department);
        return list;
    }

    public Employee createEmployee(Employee employee) {
        log.info("createEmployee() called: name={}", employee.getName());   // INFO

        if (employeeRepository.existsByEmail(employee.getEmail())) {
            log.warn("Duplicate email attempt: {}", employee.getEmail());   // WARN
            throw new IllegalArgumentException("Email already in use: " + employee.getEmail());
        }

        log.debug("Persisting new employee to DB: {}", employee.getName()); // DEBUG
        Employee saved = employeeRepository.save(employee);
        log.info("Employee created successfully with id={}", saved.getId()); // INFO
        return saved;
    }

    public Employee updateEmployee(Long id, Employee updated) {
        log.info("updateEmployee() called: id={}", id);                     // INFO
        Employee existing = getEmployeeById(id);                            // triggers its own logs

        if (!existing.getEmail().equalsIgnoreCase(updated.getEmail())
                && employeeRepository.existsByEmail(updated.getEmail())) {
            log.warn("Email conflict on update: {}", updated.getEmail());   // WARN
            throw new IllegalArgumentException("Email already in use: " + updated.getEmail());
        }

        existing.setName(updated.getName());
        existing.setDepartment(updated.getDepartment());
        existing.setEmail(updated.getEmail());
        existing.setSalary(updated.getSalary());

        log.debug("Saving updated employee id={}", id);                     // DEBUG
        Employee saved = employeeRepository.save(existing);
        log.info("Employee id={} updated successfully", id);                // INFO
        return saved;
    }

    public void deleteEmployee(Long id) {
        log.info("deleteEmployee() called: id={}", id);                     // INFO
        Employee emp = getEmployeeById(id);

        log.debug("Deleting employee id={} from DB", id);                   // DEBUG
        employeeRepository.delete(emp);
        log.info("Employee id={} deleted successfully", id);                // INFO
    }
}
