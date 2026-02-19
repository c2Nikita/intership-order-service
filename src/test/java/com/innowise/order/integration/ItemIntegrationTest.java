package com.innowise.order.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.innowise.order.dto.ItemDto;
import com.innowise.order.entity.Item;
import com.innowise.order.repository.ItemRepository;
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
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@Testcontainers
@ActiveProfiles("test")
class ItemIntegrationTest {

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
    private ItemRepository itemRepository;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setup() {
        objectMapper = new ObjectMapper();
    }

    @AfterEach
    void cleanUp() {
        itemRepository.deleteAll();
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldCreateItemAsAdmin() throws Exception {
        ItemDto dto = new ItemDto();
        dto.setName("Monitor");
        dto.setPrice(new BigDecimal("300.00"));

        mockMvc.perform(post("/api/items")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Monitor"))
                .andExpect(jsonPath("$.price").value(300.00));
    }

    @Test
    @WithMockUser(roles = "USER")
    void shouldReturnForbiddenForUserCreatingItem() throws Exception {
        ItemDto dto = new ItemDto();
        dto.setName("Laptop");
        dto.setPrice(new BigDecimal("1200.00"));

        mockMvc.perform(post("/api/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser
    void shouldGetItemById() throws Exception {
        Item item = new Item();
        item.setName("Mouse");
        item.setPrice(new BigDecimal("50.00"));
        item = itemRepository.save(item);

        mockMvc.perform(get("/api/items/{id}", item.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Mouse"))
                .andExpect(jsonPath("$.price").value(50.00));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldUpdateItemAsAdmin() throws Exception {
        Item item = new Item();
        item.setName("Old Name");
        item.setPrice(new BigDecimal("10.00"));
        item = itemRepository.save(item);

        ItemDto updateDto = new ItemDto();
        updateDto.setName("New Name");
        updateDto.setPrice(new BigDecimal("20.00"));

        mockMvc.perform(put("/api/items/{id}", item.getId())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("New Name"))
                .andExpect(jsonPath("$.price").value(20.00));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldDeleteItemAsAdmin() throws Exception {
        Item item = new Item();
        item.setName("To Delete");
        item.setPrice(new BigDecimal("1.00"));
        item = itemRepository.save(item);

        mockMvc.perform(delete("/api/items/{id}", item.getId())
                        .with(csrf()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/items/{id}", item.getId()))
                .andExpect(status().isNotFound());
    }
}