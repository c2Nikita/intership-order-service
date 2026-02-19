package com.innowise.order.service;

import com.innowise.order.dto.OrderDto;
import com.innowise.order.entity.Status;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

public interface BaseService <T> {
    T create(T dto);

    T getById(Long id);

    T update(Long id, T dto);

    void delete(Long id);
}
