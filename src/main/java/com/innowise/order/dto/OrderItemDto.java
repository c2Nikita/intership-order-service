package com.innowise.order.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class OrderItemDto {
    private Long id;

    @NotNull()
    private Long itemId;

    @NotNull()
    @Size()
    private String itemName;

    @NotNull()
    @Positive()
    private BigDecimal price;

    @Min(value = 1)
    private int quantity;
}
