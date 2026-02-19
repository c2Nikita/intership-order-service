package com.innowise.order.security;

import com.innowise.order.repository.OrderRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component("orderSecurity")
public class OrderSecurity {

    private final OrderRepository orderRepository;

    public OrderSecurity(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public boolean isOwner(Long orderId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || auth.getPrincipal() == null) {
            return false;
        }

        Long currentUserId;
        try {
            currentUserId = (Long) auth.getPrincipal();
        } catch (ClassCastException e) {
            return false;
        }

        return orderRepository.findById(orderId)
                .map(order -> order.getUserId().equals(currentUserId))
                .orElse(false);
    }
}