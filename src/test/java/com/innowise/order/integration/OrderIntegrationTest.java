package com.innowise.order.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.innowise.order.dto.OrderDto;
import com.innowise.order.dto.OrderItemDto;
import com.innowise.order.entity.Item;
import com.innowise.order.entity.Order;
import com.innowise.order.entity.Status;
import com.innowise.order.repository.ItemRepository;
import com.innowise.order.repository.OrderRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@Testcontainers
@ActiveProfiles("test")
class OrderIntegrationTest {

    private static final String POSTGRES_PASSWORD = UUID.randomUUID().toString();

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine")
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword(POSTGRES_PASSWORD);

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ItemRepository itemRepository;

    private ObjectMapper objectMapper;

    private Item testItem;

    @BeforeEach
    void setup() {
        objectMapper = new ObjectMapper();

        testItem = new Item();
        testItem.setName("Test Product");
        testItem.setPrice(BigDecimal.valueOf(100));
        testItem = itemRepository.save(testItem);
    }

    @AfterEach
    void cleanUp() {
        orderRepository.deleteAll();
        itemRepository.deleteAll();
    }

    private OrderDto createOrderDto(Long userId, Status status, int quantity) {
        OrderItemDto itemDto = new OrderItemDto();
        itemDto.setItemId(testItem.getId());
        itemDto.setQuantity(quantity);

        OrderDto dto = new OrderDto();
        dto.setUserId(userId);
        dto.setStatus(status);
        dto.setItems(List.of(itemDto));
        return dto;
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldCreateOrderAsAdmin() throws Exception {
        OrderDto dto = createOrderDto(1L, Status.NEW, 2);

        mockMvc.perform(post("/api/orders")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.items[0].itemId").value(testItem.getId()))
                .andExpect(jsonPath("$.items[0].quantity").value(2));
    }

    @Test
    @WithMockUser(roles = "USER")
    void shouldGetOrderByIdAsUser() throws Exception {
        Order order = new Order();
        order.setUserId(2L);
        order.setStatus(Status.NEW);
        order.setTotalPrice(BigDecimal.valueOf(200));
        order = orderRepository.save(order);

        mockMvc.perform(get("/api/orders/{id}", order.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(2))
                .andExpect(jsonPath("$.status").value("NEW"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldUpdateOrderAsAdmin() throws Exception {
        Order order = new Order();
        order.setUserId(3L);
        order.setStatus(Status.NEW);
        order.setTotalPrice(BigDecimal.valueOf(100));
        order = orderRepository.save(order);

        OrderDto updateDto = createOrderDto(3L, Status.COMPLETED, 1);

        mockMvc.perform(put("/api/orders/{id}", order.getId())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.items[0].itemId").value(testItem.getId()));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldDeleteOrderAsAdmin() throws Exception {
        Order order = new Order();
        order.setUserId(4L);
        order.setStatus(Status.NEW);
        order.setTotalPrice(BigDecimal.valueOf(50));
        order = orderRepository.save(order);

        mockMvc.perform(delete("/api/orders/{id}", order.getId())
                        .with(csrf()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/orders/{id}", order.getId()))
                .andExpect(status().isNotFound());
    }
}
