package com.innowise.order.service;

import com.innowise.order.dto.OrderDto;
import com.innowise.order.entity.Status;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


import java.time.LocalDateTime;
import java.util.List;

public interface OrderService extends BaseService<OrderDto> {
    List<OrderDto> getByUserId(Long userId);

    Page<OrderDto> getAll(
            List<Status> statuses,
            LocalDateTime start,
            LocalDateTime end,
            Pageable pageable
    );
}
