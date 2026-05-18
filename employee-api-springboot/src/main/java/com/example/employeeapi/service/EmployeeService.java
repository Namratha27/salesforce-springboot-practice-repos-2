package com.example.employeeapi.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.example.employeeapi.entity.Employee;
import com.example.employeeapi.exception.ResourceNotFoundException;
import com.example.employeeapi.repository.EmployeeRepository;

@Service
@Transactional
public class EmployeeService {

	private static final Logger log = LoggerFactory.getLogger(EmployeeService.class);

	private final EmployeeRepository employeeRepository;

	public EmployeeService(EmployeeRepository employeeRepository) {
		this.employeeRepository = employeeRepository;
	}

	@Transactional(readOnly = true)
	public Page<Employee> findEmployees(String department, Pageable pageable) {
		log.info("Finding employees department={} page={} size={} sort={}", department, pageable.getPageNumber(),
				pageable.getPageSize(), pageable.getSort());
		if (StringUtils.hasText(department)) {
			log.debug("Querying employees by department");
			return employeeRepository.findByDepartmentIgnoreCase(department.trim(), pageable);
		}
		log.debug("Querying all employees");
		return employeeRepository.findAll(pageable);
	}

	@Transactional(readOnly = true)
	public Employee findEmployee(Long id) {
		log.info("Finding employee id={}", id);
		return employeeRepository.findById(id)
			.orElseThrow(() -> new ResourceNotFoundException("Employee " + id + " not found"));
	}

	public Employee createEmployee(Employee employee) {
		log.info("Creating employee name={} department={}", employee.getName(), employee.getDepartment());
		log.debug("Saving employee entity");
		employee.setId(null);
		normalize(employee);
		return employeeRepository.save(employee);
	}

	public Employee updateEmployee(Long id, Employee employee) {
		log.info("Updating employee id={}", id);
		Employee existing = findEmployee(id);
		existing.setName(employee.getName());
		existing.setDepartment(employee.getDepartment());
		existing.setTitle(employee.getTitle());
		normalize(existing);
		log.debug("Persisting updated employee id={}", id);
		return employeeRepository.save(existing);
	}

	public void deleteEmployee(Long id) {
		log.info("Deleting employee id={}", id);
		Employee existing = findEmployee(id);
		log.debug("Deleting employee entity id={}", id);
		employeeRepository.delete(existing);
	}

	private void normalize(Employee employee) {
		if (employee.getName() != null) {
			employee.setName(employee.getName().trim());
		}
		if (employee.getDepartment() != null) {
			employee.setDepartment(employee.getDepartment().trim());
		}
		if (employee.getTitle() != null) {
			employee.setTitle(employee.getTitle().trim());
		}
	}
}
