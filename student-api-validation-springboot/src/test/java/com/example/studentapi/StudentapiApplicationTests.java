package com.example.studentapi;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.example.studentapi.entity.Student;
import com.example.studentapi.repository.StudentRepository;

@SpringBootTest
@AutoConfigureMockMvc
class StudentapiApplicationTests {

	private final MockMvc mockMvc;

	private final StudentRepository studentRepository;

	@Autowired
	StudentapiApplicationTests(MockMvc mockMvc, StudentRepository studentRepository) {
		this.mockMvc = mockMvc;
		this.studentRepository = studentRepository;
	}

	@BeforeEach
	void setUp() {
		studentRepository.deleteAll();
	}

	@Test
	void createsAndListsStudents() throws Exception {
		mockMvc.perform(post("/students")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"firstName":"Ada","lastName":"Lovelace","email":"ada@example.com","course":"Algorithms"}
						"""))
			.andExpect(status().isCreated())
			.andExpect(header().exists("Location"))
			.andExpect(jsonPath("$.firstName").value("Ada"))
			.andExpect(jsonPath("$.course").value("Algorithms"));

		mockMvc.perform(get("/students"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.content", hasSize(1)))
			.andExpect(jsonPath("$.page.totalElements").value(1))
			.andExpect(jsonPath("$.page.number").value(0))
			.andExpect(jsonPath("$.page.size").value(20));
	}

	@Test
	void paginatesAndSortsStudents() throws Exception {
		studentRepository.save(new Student("Maya", "Zephyr", "maya@example.com", "Math"));
		studentRepository.save(new Student("Ava", "Baker", "ava@example.com", "Physics"));
		studentRepository.save(new Student("Noah", "Chen", "noah@example.com", "Algorithms"));

		mockMvc.perform(get("/students")
				.param("page", "0")
				.param("size", "2")
				.param("sort", "lastName,asc"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.content", hasSize(2)))
			.andExpect(jsonPath("$.content[0].lastName").value("Baker"))
			.andExpect(jsonPath("$.content[1].lastName").value("Chen"))
			.andExpect(jsonPath("$.page.totalElements").value(3))
			.andExpect(jsonPath("$.page.totalPages").value(2))
			.andExpect(jsonPath("$.page.size").value(2));
	}

	@Test
	void getsStudentById() throws Exception {
		Student student = studentRepository.save(new Student("Grace", "Hopper", "grace@example.com", "Compilers"));

		mockMvc.perform(get("/students/{id}", student.getId()))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.lastName").value("Hopper"));
	}

	@Test
	void returnsNotFoundForMissingStudent() throws Exception {
		mockMvc.perform(get("/students/404"))
			.andExpect(status().isNotFound())
			.andExpect(jsonPath("$.message").value("Student 404 not found"));
	}

	@Test
	void returnsCleanValidationErrors() throws Exception {
		mockMvc.perform(post("/students")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"firstName":null,"lastName":"A","email":"not-email","course":"J"}
						"""))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.message").value("Validation failed"))
			.andExpect(jsonPath("$.fieldErrors.firstName").value("firstName is required"))
			.andExpect(jsonPath("$.fieldErrors.lastName").value("lastName must be between 2 and 50 characters"))
			.andExpect(jsonPath("$.fieldErrors.email").value("email must be valid"))
			.andExpect(jsonPath("$.fieldErrors.course").value("course must be between 2 and 50 characters"));
	}

}
