package com.innowise.order.service.impl;

import com.innowise.order.client.UserClient;
import com.innowise.order.dto.OrderDto;
import com.innowise.order.dto.OrderItemDto;
import com.innowise.order.entity.Item;
import com.innowise.order.entity.Order;
import com.innowise.order.entity.OrderItem;
import com.innowise.order.entity.Status;
import com.innowise.order.exception.NotFoundException;
import com.innowise.order.exception.ValidationException;
import com.innowise.order.mapper.OrderMapper;
import com.innowise.order.repository.ItemRepository;
import com.innowise.order.repository.OrderRepository;
import com.innowise.order.service.BaseService;
import com.innowise.order.service.OrderService;
import com.innowise.order.specification.OrderSpecification;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class OrderServiceImpl implements OrderService {

    private static final String ORDER_DTO_MUST_NOT_BE_NULL = "Order dto must not be null";
    private static final String ORDER_ID_MUST_NOT_BE_NULL = "Order id must not be null";
    private static final String USER_ID_MUST_NOT_BE_NULL = "User id must not be null";
    private static final String ORDER_NOT_FOUND = "Order not found with this id";
    private static final String ITEM_NOT_FOUND = "Item not found with id: ";

    private final OrderRepository orderRepository;
    private final ItemRepository itemRepository;
    private final OrderMapper orderMapper;
    private final UserClient userClient;

    public OrderServiceImpl(OrderRepository orderRepository,
                            OrderMapper orderMapper,
                            UserClient userClient,
                            ItemRepository itemRepository) {
        this.orderRepository = orderRepository;
        this.orderMapper = orderMapper;
        this.userClient = userClient;
        this.itemRepository = itemRepository;
    }

    @Override
    @Transactional
    public OrderDto create(OrderDto dto) {
        validateDto(dto);
        Order order = orderMapper.toEntity(dto);

        enrichAndLinkItems(order.getItems(), order);

        if (order.getItems() != null) {
            order.setTotalPrice(calculateTotalPrice(order));
        }

        Order savedOrder = orderRepository.save(order);
        return enrichWithUser(savedOrder);
    }

    @Override
    public OrderDto getById(Long id) {
        validateId(id);

        return orderRepository.findById(id)
                .map(this::enrichWithUser)
                .orElseThrow(() -> new NotFoundException(ORDER_NOT_FOUND));
    }

    @Override
    public Page<OrderDto> getAll(List<Status> statuses, LocalDateTime start, LocalDateTime end, Pageable pageable) {
        Specification<Order> specification = Specification
                .where(OrderSpecification.hasStatuses(statuses))
                .and(OrderSpecification.createdBetween(start, end));

        return orderRepository.findAll(specification, pageable)
                .map(this::enrichWithUser);
    }

    @Override
    public List<OrderDto> getByUserId(Long userId) {
        if (userId == null) {
            throw new ValidationException(USER_ID_MUST_NOT_BE_NULL);
        }

        return orderRepository.findByUserId(userId)
                .stream()
                .map(this::enrichWithUser)
                .toList();
    }

    @Override
    @Transactional
    public OrderDto update(Long id, OrderDto dto) {
        validateId(id);
        validateDto(dto);

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(ORDER_NOT_FOUND));

        if (dto.getStatus() != null) {
            order.setStatus(dto.getStatus());
        }

        if (dto.getItems() != null) {
            order.getItems().clear();

            List<OrderItem> newItems = orderMapper.toEntity(dto).getItems();
            enrichAndLinkItems(newItems, order);

            order.getItems().addAll(newItems);
            order.setTotalPrice(calculateTotalPrice(order));
        }

        return enrichWithUser(orderRepository.save(order));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        validateId(id);
        if (!orderRepository.existsById(id)) {
            throw new NotFoundException(ORDER_NOT_FOUND);
        }
        orderRepository.deleteById(id);
    }

    private void enrichAndLinkItems(List<OrderItem> items, Order order) {
        if (items == null || items.isEmpty()) {
            return;
        }

        List<Long> itemIds = items.stream()
                .map(i -> i.getItem().getId())
                .toList();

        Map<Long, Item> dbItems = itemRepository.findAllById(itemIds).stream()
                .collect(Collectors.toMap(Item::getId, Function.identity()));

        for (OrderItem item : items) {
            Long stubId = item.getItem().getId();
            Item realItem = dbItems.get(stubId);

            if (realItem == null) {
                throw new NotFoundException(ITEM_NOT_FOUND + stubId);
            }

            item.setItem(realItem);
            item.setOrder(order);
        }
    }

    private OrderDto enrichWithUser(Order order) {
        OrderDto dto = orderMapper.toDto(order);
        dto.setUser(userClient.getUserById(order.getUserId()));
        return dto;
    }

    private BigDecimal calculateTotalPrice(Order order) {
        if (order.getItems() == null) return BigDecimal.ZERO;
        return order.getItems().stream()
                .map(i -> i.getItem().getPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void validateId(Long id) {
        if (id == null) throw new ValidationException(ORDER_ID_MUST_NOT_BE_NULL);
    }

    private void validateDto(OrderDto dto) {
        if (dto == null) throw new ValidationException(ORDER_DTO_MUST_NOT_BE_NULL);
    }
}