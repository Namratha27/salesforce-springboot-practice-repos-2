package com.example.employeeapi;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;

import com.example.employeeapi.entity.Employee;
import com.example.employeeapi.repository.EmployeeRepository;

@SpringBootTest
@AutoConfigureMockMvc
class EmployeeapiApplicationTests {

	private final MockMvc mockMvc;

	private final EmployeeRepository employeeRepository;

	@Autowired
	EmployeeapiApplicationTests(MockMvc mockMvc, EmployeeRepository employeeRepository) {
		this.mockMvc = mockMvc;
		this.employeeRepository = employeeRepository;
	}

	@BeforeEach
	void setUp() {
		employeeRepository.deleteAll();
	}

	@Test
	void createsAndReadsEmployee() throws Exception {
		mockMvc.perform(post("/employees")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"name":"Ada Lovelace","department":"IT","title":"Architect"}
						"""))
			.andExpect(status().isCreated())
			.andExpect(header().exists("Location"))
			.andExpect(jsonPath("$.name").value("Ada Lovelace"))
			.andExpect(jsonPath("$.department").value("IT"));

		mockMvc.perform(get("/employees"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.content", hasSize(1)))
			.andExpect(jsonPath("$.page.totalElements").value(1))
			.andExpect(jsonPath("$.page.number").value(0))
			.andExpect(jsonPath("$.page.size").value(20));
	}

	@Test
	void filtersByDepartment() throws Exception {
		employeeRepository.save(new Employee("Grace Hopper", "IT", "Engineer"));
		employeeRepository.save(new Employee("Katherine Johnson", "Finance", "Analyst"));

		mockMvc.perform(get("/employees").param("department", "it"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.content", hasSize(1)))
			.andExpect(jsonPath("$.page.totalElements").value(1))
			.andExpect(jsonPath("$.content[0].name").value("Grace Hopper"));
	}

	@Test
	void paginatesAndSortsEmployees() throws Exception {
		employeeRepository.save(new Employee("Charlie Young", "IT", "Engineer"));
		employeeRepository.save(new Employee("Alice Walker", "IT", "Engineer"));
		employeeRepository.save(new Employee("Bob Smith", "IT", "Engineer"));

		mockMvc.perform(get("/employees")
				.param("page", "0")
				.param("size", "2")
				.param("sort", "name,asc"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.content", hasSize(2)))
			.andExpect(jsonPath("$.content[0].name").value("Alice Walker"))
			.andExpect(jsonPath("$.content[1].name").value("Bob Smith"))
			.andExpect(jsonPath("$.page.totalElements").value(3))
			.andExpect(jsonPath("$.page.totalPages").value(2))
			.andExpect(jsonPath("$.page.number").value(0))
			.andExpect(jsonPath("$.page.size").value(2));
	}

	@Test
	void returnsNotFoundForMissingEmployee() throws Exception {
		mockMvc.perform(get("/employees/99"))
			.andExpect(status().isNotFound())
			.andExpect(jsonPath("$.message").value("Employee 99 not found"));
	}

	@Test
	void rejectsBlankNameAndDepartment() throws Exception {
		mockMvc.perform(post("/employees")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"name":"","department":" "}
						"""))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.fieldErrors.name").value("name is required"))
			.andExpect(jsonPath("$.fieldErrors.department").value("department is required"));
	}

	@Test
	void updatesAndDeletesEmployee() throws Exception {
		Employee employee = employeeRepository.save(new Employee("Old Name", "HR", "Coordinator"));

		mockMvc.perform(put("/employees/{id}", employee.getId())
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"name":"New Name","department":"People","title":"Manager"}
						"""))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.name").value("New Name"))
			.andExpect(jsonPath("$.department").value("People"));

		mockMvc.perform(delete("/employees/{id}", employee.getId()))
			.andExpect(status().isNoContent());

		mockMvc.perform(get("/employees/{id}", employee.getId()))
			.andExpect(status().isNotFound());
	}

}
