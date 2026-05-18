package com.example.productapi;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.example.productapi.entity.Product;
import com.example.productapi.repository.ProductRepository;

@SpringBootTest
@AutoConfigureMockMvc
class ProductapiApplicationTests {

	private final MockMvc mockMvc;

	private final ProductRepository productRepository;

	@Autowired
	ProductapiApplicationTests(MockMvc mockMvc, ProductRepository productRepository) {
		this.mockMvc = mockMvc;
		this.productRepository = productRepository;
	}

	@BeforeEach
	void setUp() {
		productRepository.deleteAll();
	}

	@Test
	void createsAndReadsProduct() throws Exception {
		mockMvc.perform(post("/products")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"name":"Keyboard","sku":"KEY-001","stockQuantity":12,"price":49.99}
						"""))
			.andExpect(status().isCreated())
			.andExpect(header().exists("Location"))
			.andExpect(jsonPath("$.sku").value("KEY-001"))
			.andExpect(jsonPath("$.stockQuantity").value(12));

		mockMvc.perform(get("/products"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.content", hasSize(1)))
			.andExpect(jsonPath("$.page.totalElements").value(1))
			.andExpect(jsonPath("$.page.number").value(0))
			.andExpect(jsonPath("$.page.size").value(20));
	}

	@Test
	void filtersLowStockProducts() throws Exception {
		productRepository.save(new Product("Mouse", "MOU-001", 4, BigDecimal.valueOf(19.99)));
		productRepository.save(new Product("Monitor", "MON-001", 25, BigDecimal.valueOf(199.99)));

		mockMvc.perform(get("/products/low-stock").param("threshold", "10"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.content", hasSize(1)))
			.andExpect(jsonPath("$.page.totalElements").value(1))
			.andExpect(jsonPath("$.content[0].sku").value("MOU-001"));
	}

	@Test
	void paginatesAndSortsProducts() throws Exception {
		productRepository.save(new Product("Webcam", "WEB-001", 7, BigDecimal.valueOf(89.99)));
		productRepository.save(new Product("Adapter", "ADP-001", 4, BigDecimal.valueOf(12.99)));
		productRepository.save(new Product("Cable", "CBL-001", 30, BigDecimal.valueOf(8.99)));

		mockMvc.perform(get("/products")
				.param("page", "0")
				.param("size", "2")
				.param("sort", "name,asc"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.content", hasSize(2)))
			.andExpect(jsonPath("$.content[0].name").value("Adapter"))
			.andExpect(jsonPath("$.content[1].name").value("Cable"))
			.andExpect(jsonPath("$.page.totalElements").value(3))
			.andExpect(jsonPath("$.page.totalPages").value(2))
			.andExpect(jsonPath("$.page.size").value(2));
	}

	@Test
	void returnsNotFoundForMissingProduct() throws Exception {
		mockMvc.perform(get("/products/77"))
			.andExpect(status().isNotFound())
			.andExpect(jsonPath("$.message").value("Product 77 not found"));
	}

	@Test
	void rejectsInvalidProductPayload() throws Exception {
		mockMvc.perform(post("/products")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"name":"","sku":"","stockQuantity":-1,"price":-3}
						"""))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.fieldErrors.name").value("name is required"))
			.andExpect(jsonPath("$.fieldErrors.sku").value("sku is required"))
			.andExpect(jsonPath("$.fieldErrors.stockQuantity").value("stockQuantity must be zero or greater"))
			.andExpect(jsonPath("$.fieldErrors.price").value("price must be zero or greater"));
	}

	@Test
	void updatesAndDeletesProduct() throws Exception {
		Product product = productRepository.save(new Product("Desk", "DSK-001", 5, BigDecimal.valueOf(99.99)));

		mockMvc.perform(put("/products/{id}", product.getId())
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"name":"Standing Desk","sku":"DSK-002","stockQuantity":8,"price":129.99}
						"""))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.name").value("Standing Desk"))
			.andExpect(jsonPath("$.stockQuantity").value(8));

		mockMvc.perform(delete("/products/{id}", product.getId()))
			.andExpect(status().isNoContent());

		mockMvc.perform(get("/products/{id}", product.getId()))
			.andExpect(status().isNotFound());
	}
}
