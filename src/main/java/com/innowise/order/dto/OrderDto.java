package com.innowise.order.dto;

import com.innowise.order.entity.Status;
import jakarta.validation.Valid;
import lombok.Getter;
import lombok.Setter;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class OrderDto {
    private Long id;

    @NotNull()
    private Long userId;

    @NotNull()
    private Status status;

    private BigDecimal totalPrice;

    private LocalDateTime createdAt;

    @Valid
    @NotNull()
    @Size(min = 1)
    private List<OrderItemDto> items;

    private UserDto user;
}