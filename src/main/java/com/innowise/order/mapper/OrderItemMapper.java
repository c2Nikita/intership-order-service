package com.innowise.order.mapper;

import com.innowise.order.dto.OrderItemDto;
import com.innowise.order.entity.OrderItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface OrderItemMapper {

    @Mapping(target = "itemId", source = "item.id")
    @Mapping(target = "itemName", source = "item.name")
    @Mapping(target = "price", source = "item.price")
    OrderItemDto toDto(OrderItem orderItem);

    @Mapping(target = "item.id", source = "itemId")
    OrderItem toEntity(OrderItemDto orderItemDto);
}
