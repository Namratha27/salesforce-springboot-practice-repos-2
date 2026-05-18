package com.example.loggingemployeeapi.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.example.loggingemployeeapi.entity.Employee;
import com.example.loggingemployeeapi.exception.ResourceNotFoundException;
import com.example.loggingemployeeapi.repository.EmployeeRepository;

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
		log.info("Service call findEmployees department={} page={} size={} sort={}", department,
				pageable.getPageNumber(), pageable.getPageSize(), pageable.getSort());
		if (StringUtils.hasText(department)) {
			log.debug("DB operation find employees by department={}", department);
			return employeeRepository.findByDepartmentIgnoreCase(department.trim(), pageable);
		}
		log.debug("DB operation find all employees");
		return employeeRepository.findAll(pageable);
	}

	@Transactional(readOnly = true)
	public Employee findEmployee(Long id) {
		log.info("Service call findEmployee id={}", id);
		log.debug("DB operation find employee by id={}", id);
		return employeeRepository.findById(id)
			.orElseThrow(() -> new ResourceNotFoundException("Employee " + id + " not found"));
	}

	public Employee createEmployee(Employee employee) {
		log.info("Service call createEmployee name={} department={}", employee.getName(), employee.getDepartment());
		employee.setId(null);
		normalize(employee);
		log.debug("DB operation save new employee");
		return employeeRepository.save(employee);
	}

	public Employee updateEmployee(Long id, Employee employee) {
		log.info("Service call updateEmployee id={}", id);
		Employee existing = findEmployee(id);
		existing.setName(employee.getName());
		existing.setDepartment(employee.getDepartment());
		existing.setTitle(employee.getTitle());
		normalize(existing);
		log.debug("DB operation save updated employee id={}", id);
		return employeeRepository.save(existing);
	}

	public void deleteEmployee(Long id) {
		log.info("Service call deleteEmployee id={}", id);
		Employee existing = findEmployee(id);
		log.debug("DB operation delete employee id={}", id);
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
