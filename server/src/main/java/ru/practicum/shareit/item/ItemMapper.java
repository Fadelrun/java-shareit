package ru.practicum.shareit.item;

import ru.practicum.shareit.booking.dto.BookingDto;
import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.model.Item;

import java.util.List;


public class ItemMapper {
    private ItemMapper() {
    }

    public static ItemDto toDto(Item item) {
        ItemDto dto = new ItemDto();
        dto.setId(item.getId());
        dto.setName(item.getName());
        dto.setDescription(item.getDescription());
        dto.setAvailable(item.getAvailable());
        dto.setOwnerId(item.getOwner().getId());
        return dto;
    }

    public static ItemDto toDto(Item item,
                                BookingDto lastBooking,
                                BookingDto nextBooking,
                                List<CommentDto> comments) {
        ItemDto dto = toDto(item);
        dto.setLastBooking(lastBooking);
        dto.setNextBooking(nextBooking);
        dto.setComments(comments);

        dto.setRequestId(item.getRequest() != null ? item.getRequest().getId() : null);

        return dto;
    }
}
