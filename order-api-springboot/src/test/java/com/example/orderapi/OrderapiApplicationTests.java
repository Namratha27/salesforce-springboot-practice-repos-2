package com.example.orderapi;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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

import com.example.orderapi.entity.Customer;
import com.example.orderapi.entity.CustomerOrder;
import com.example.orderapi.entity.OrderStatus;
import com.example.orderapi.repository.CustomerOrderRepository;

@SpringBootTest
@AutoConfigureMockMvc
class OrderapiApplicationTests {

	private final MockMvc mockMvc;

	private final CustomerOrderRepository orderRepository;

	@Autowired
	OrderapiApplicationTests(MockMvc mockMvc, CustomerOrderRepository orderRepository) {
		this.mockMvc = mockMvc;
		this.orderRepository = orderRepository;
	}

	@BeforeEach
	void setUp() {
		orderRepository.deleteAll();
	}

	@Test
	void createsOrderWithCreatedStatus() throws Exception {
		mockMvc.perform(post("/orders")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"customerName":"Maya Chen","customerEmail":"maya@example.com","itemName":"Laptop","quantity":2}
						"""))
			.andExpect(status().isCreated())
			.andExpect(header().exists("Location"))
			.andExpect(jsonPath("$.status").value("CREATED"))
			.andExpect(jsonPath("$.customer.name").value("Maya Chen"))
			.andExpect(jsonPath("$.itemName").value("Laptop"));
	}

	@Test
	void filtersOrdersByStatus() throws Exception {
		orderRepository.save(new CustomerOrder(new Customer("Ava Patel", "ava@example.com"), "Phone", 1,
				OrderStatus.SHIPPED));
		orderRepository.save(new CustomerOrder(new Customer("Noah Kim", "noah@example.com"), "Tablet", 1,
				OrderStatus.CREATED));

		mockMvc.perform(get("/orders").param("status", "SHIPPED"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.content", hasSize(1)))
			.andExpect(jsonPath("$.page.totalElements").value(1))
			.andExpect(jsonPath("$.content[0].customer.name").value("Ava Patel"));
	}

	@Test
	void paginatesAndSortsOrders() throws Exception {
		orderRepository.save(new CustomerOrder(new Customer("Ava Patel", "ava@example.com"), "Webcam", 1,
				OrderStatus.CREATED));
		orderRepository.save(new CustomerOrder(new Customer("Noah Kim", "noah@example.com"), "Adapter", 2,
				OrderStatus.CREATED));
		orderRepository.save(new CustomerOrder(new Customer("Mia Wong", "mia@example.com"), "Cable", 3,
				OrderStatus.CREATED));

		mockMvc.perform(get("/orders")
				.param("page", "0")
				.param("size", "2")
				.param("sort", "itemName,asc"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.content", hasSize(2)))
			.andExpect(jsonPath("$.content[0].itemName").value("Adapter"))
			.andExpect(jsonPath("$.content[1].itemName").value("Cable"))
			.andExpect(jsonPath("$.page.totalElements").value(3))
			.andExpect(jsonPath("$.page.totalPages").value(2))
			.andExpect(jsonPath("$.page.size").value(2));
	}

	@Test
	void updatesStatusThroughValidWorkflow() throws Exception {
		CustomerOrder order = orderRepository.save(new CustomerOrder(new Customer("Sam Lee", null), "Chair", 1,
				OrderStatus.CREATED));

		mockMvc.perform(put("/orders/{id}/status", order.getId())
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"status":"SHIPPED"}
						"""))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.status").value("SHIPPED"));
	}

	@Test
	void rejectsInvalidStatusTransition() throws Exception {
		CustomerOrder order = orderRepository.save(new CustomerOrder(new Customer("Riley Stone", null), "Desk", 1,
				OrderStatus.CREATED));

		mockMvc.perform(put("/orders/{id}/status", order.getId())
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"status":"DELIVERED"}
						"""))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.message").value("Cannot update order from CREATED to DELIVERED"));
	}

	@Test
	void rejectsMissingStatusUpdate() throws Exception {
		CustomerOrder order = orderRepository.save(new CustomerOrder(new Customer("Taylor Ng", null), "Monitor", 1,
				OrderStatus.CREATED));

		mockMvc.perform(put("/orders/{id}/status", order.getId())
				.contentType(MediaType.APPLICATION_JSON)
				.content("{}"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.fieldErrors.status").value("status is required"));
	}

	@Test
	void returnsNotFoundForMissingOrder() throws Exception {
		mockMvc.perform(get("/orders/123"))
			.andExpect(status().isNotFound())
			.andExpect(jsonPath("$.message").value("Order 123 not found"));
	}

}
