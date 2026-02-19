package com.innowise.order.service.impl;

import com.innowise.order.dto.ItemDto;
import com.innowise.order.entity.Item;
import com.innowise.order.entity.Status;
import com.innowise.order.exception.NotFoundException;
import com.innowise.order.exception.ValidationException;
import com.innowise.order.mapper.ItemMapper;
import com.innowise.order.repository.ItemRepository;
import com.innowise.order.service.ItemService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ItemServiceImpl implements ItemService {

    private static final String ITEM_DTO_MUST_NOT_BE_NULL = "Item dto must not be null";
    private static final String ITEM_ID_MUST_NOT_BE_NULL = "Item id must not be null";
    private static final String ITEM_NOT_FOUND = "Item not found with id: ";

    private final ItemRepository itemRepository;

    public final ItemMapper itemMapper;

    public ItemServiceImpl(ItemMapper itemMapper, ItemRepository itemRepository) {
        this.itemMapper = itemMapper;
        this.itemRepository = itemRepository;
    }

    @Override
    @Transactional
    public ItemDto create(ItemDto dto) {
        validateDto(dto);
        Item item = itemMapper.toEntity(dto);
        Item savedItem = itemRepository.save(item);
        return itemMapper.toDto(savedItem);
    }

    @Override
    @Transactional
    public ItemDto update(Long id, ItemDto dto) {
        validateId(id);
        validateDto(dto);

        Item item = itemRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(ITEM_NOT_FOUND + id));

        item.setName(dto.getName());
        item.setPrice(dto.getPrice());

        Item updatedItem = itemRepository.save(item);
        return itemMapper.toDto(updatedItem);
    }

    @Override
    public List<ItemDto> getAll() {
        return itemRepository.findAll().stream()
                .map(itemMapper::toDto)
                .toList();
    }

    @Override
    public ItemDto getById(Long id) {
        validateId(id);
        return itemRepository.findById(id)
                .map(itemMapper::toDto)
                .orElseThrow(() -> new NotFoundException(ITEM_NOT_FOUND + id));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        validateId(id);
        if (!itemRepository.existsById(id)) {
            throw new NotFoundException(ITEM_NOT_FOUND + id);
        }
        itemRepository.deleteById(id);
    }

    private void validateId(Long id) {
        if (id == null) {
            throw new ValidationException(ITEM_ID_MUST_NOT_BE_NULL);
        }
    }

    private void validateDto(ItemDto dto) {
        if (dto == null) {
            throw new ValidationException(ITEM_DTO_MUST_NOT_BE_NULL);
        }
    }
}
