package com.innowise.order.service;

import com.innowise.order.dto.ItemDto;

import java.util.List;

public interface ItemService extends BaseService<ItemDto> {
    List<ItemDto> getAll();
}
