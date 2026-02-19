package com.innowise.order.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class ItemDto {
    private Long id;
    @NotNull()
    private String name;
    @NotNull()
    private BigDecimal price;
}
