package com.innowise.order.service.impl;

import com.innowise.order.client.UserClient;
import com.innowise.order.dto.OrderDto;
import com.innowise.order.dto.OrderItemDto;
import com.innowise.order.dto.UserDto;
import com.innowise.order.entity.Item;
import com.innowise.order.entity.Order;
import com.innowise.order.entity.OrderItem;
import com.innowise.order.exception.NotFoundException;
import com.innowise.order.mapper.OrderMapper;
import com.innowise.order.repository.ItemRepository;
import com.innowise.order.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private ItemRepository itemRepository;
    @Mock
    private UserClient userClient;
    @Mock
    private OrderMapper orderMapper;

    @InjectMocks
    private OrderServiceImpl orderService;

    @Test
    void create_ShouldReturnDto_WhenValid() {
        Long targetItemId = 1L;
        Long userId = 2L;

        OrderDto inputDto = new OrderDto();
        inputDto.setUserId(userId);
        OrderItemDto itemDto = new OrderItemDto();
        itemDto.setItemId(targetItemId);
        itemDto.setQuantity(2);
        inputDto.setItems(List.of(itemDto));

        Item innerItem = new Item();
        innerItem.setId(targetItemId);
        innerItem.setName("Laptop");
        innerItem.setPrice(new BigDecimal("1500.00"));

        OrderItem orderItem = new OrderItem();
        orderItem.setItem(innerItem);
        orderItem.setQuantity(2);

        Order orderEntity = new Order();
        orderEntity.setUserId(userId);
        orderEntity.setItems(List.of(orderItem));

        UserDto userDto = new UserDto();
        userDto.setId(userId);
        userDto.setName("Nikita");

        OrderDto resultDto = new OrderDto();
        resultDto.setTotalPrice(new BigDecimal("3000.00"));
        resultDto.setUser(userDto);

        when(orderMapper.toEntity(any(OrderDto.class))).thenReturn(orderEntity);
        when(itemRepository.findAllById(anyList())).thenReturn(List.of(innerItem));
        when(orderRepository.save(any(Order.class))).thenReturn(orderEntity);
        when(userClient.getUserById(userId)).thenReturn(userDto);
        when(orderMapper.toDto(any(Order.class))).thenReturn(resultDto);

        OrderDto result = orderService.create(inputDto);

        assertNotNull(result);
        assertEquals(new BigDecimal("3000.00"), result.getTotalPrice());
        assertEquals(userId, result.getUser().getId());

        verify(itemRepository).findAllById(anyList());
        verify(orderRepository).save(any(Order.class));
        verify(userClient).getUserById(userId);
    }

    @Test
    void getById_ShouldThrow_WhenNotFound() {
        when(orderRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> orderService.getById(1L));
    }

    @Test
    void getAll_ShouldReturnPage() {
        Order order = new Order();
        order.setId(1L);
        order.setUserId(2L);
        Page<Order> page = new PageImpl<>(List.of(order));

        UserDto userDto = new UserDto();
        userDto.setId(2L);

        when(orderRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(page);
        when(userClient.getUserById(2L)).thenReturn(userDto);

        OrderDto dto = new OrderDto();
        dto.setId(1L);
        when(orderMapper.toDto(any(Order.class))).thenReturn(dto);

        Page<OrderDto> result = orderService.getAll(null, null, null, Pageable.unpaged());

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(orderMapper, times(1)).toDto(any());
    }
}