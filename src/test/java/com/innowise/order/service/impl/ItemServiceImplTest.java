package com.innowise.order.service.impl;

import com.innowise.order.dto.ItemDto;
import com.innowise.order.entity.Item;
import com.innowise.order.exception.NotFoundException;
import com.innowise.order.mapper.ItemMapper;
import com.innowise.order.repository.ItemRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ItemServiceImplTest {

    @Mock
    private ItemRepository itemRepository;

    @Mock
    private ItemMapper itemMapper;

    @InjectMocks
    private ItemServiceImpl itemService;

    @Test
    void create_ShouldReturnDto() {
        ItemDto dto = new ItemDto();
        dto.setName("Laptop");

        Item item = new Item();
        item.setId(1L);

        when(itemMapper.toEntity(dto)).thenReturn(item);
        when(itemRepository.save(item)).thenReturn(item);
        when(itemMapper.toDto(item)).thenReturn(dto);

        ItemDto result = itemService.create(dto);

        assertNotNull(result);
        verify(itemRepository).save(item);
    }

    @Test
    void getById_ShouldReturnDto_WhenFound() {
        Item item = new Item();
        item.setId(1L);
        ItemDto dto = new ItemDto();

        when(itemRepository.findById(1L)).thenReturn(Optional.of(item));
        when(itemMapper.toDto(item)).thenReturn(dto);

        ItemDto result = itemService.getById(1L);

        assertNotNull(result);
    }

    @Test
    void getById_ShouldThrow_WhenNotFound() {
        when(itemRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> itemService.getById(1L));
    }

    @Test
    void getAll_ShouldReturnList() {
        when(itemRepository.findAll()).thenReturn(List.of(new Item()));
        when(itemMapper.toDto(any())).thenReturn(new ItemDto());

        List<ItemDto> result = itemService.getAll();

        assertFalse(result.isEmpty());
    }

    @Test
    void delete_ShouldCallRepository() {
        when(itemRepository.existsById(1L)).thenReturn(true);
        itemService.delete(1L);
        verify(itemRepository).deleteById(1L);
    }
}