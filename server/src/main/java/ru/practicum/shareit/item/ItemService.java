package ru.practicum.shareit.item;

import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.dto.ItemDto;

import java.util.List;

public interface ItemService {
    ItemDto create(Long userId, ItemDto dto);

    ItemDto update(Long userId, Long itemId, ItemDto dto);

    List<ItemDto> getAllByOwner(Long ownerId);

    List<ItemDto> search(String text);

    ItemDto getById(Long itemId, Long userId);

    CommentDto addComment(Long userId, Long itemId, CommentDto dto);
}
