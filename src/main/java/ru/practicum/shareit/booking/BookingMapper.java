package ru.practicum.shareit.booking;

import ru.practicum.shareit.booking.dto.BookingDto;

public final class BookingMapper {
    private BookingMapper() {
    }

    public static BookingDto toDto(Booking booking) {
        BookingDto dto = new BookingDto();
        dto.setId(booking.getId());
        dto.setStart(booking.getStart());
        dto.setEnd(booking.getEnd());
        dto.setStatus(booking.getStatus());
        dto.setItem(new BookingDto.ItemSummary(
                booking.getItem().getId(), booking.getItem().getName()));
        dto.setBooker(new BookingDto.BookerSummary(booking.getBooker().getId()));

        return dto;
    }

    public static BookingDto toDtoOrNull(Booking booking) {
        return booking == null ? null : toDto(booking);
    }
}
