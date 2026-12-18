package ru.practicum.shareit.booking;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;
import org.springframework.boot.test.json.JsonContent;
import ru.practicum.shareit.booking.dto.BookingDto;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@JsonTest
class BookingDtoJsonTest {

    @Autowired
    private JacksonTester<BookingDto> json;

    @Test
    void serialize_shouldIncludeBookingDetails() throws Exception {
        BookingDto dto = new BookingDto();
        dto.setId(100L);
        dto.setStart(LocalDateTime.of(2025, 1, 1, 10, 0));
        dto.setEnd(LocalDateTime.of(2025, 1, 2, 10, 0));
        dto.setStatus(BookingStatus.WAITING);

        dto.setItem(new BookingDto.ItemSummary(5L, "Дрель"));
        dto.setBooker(new BookingDto.BookerSummary(1L));

        JsonContent<BookingDto> content = json.write(dto);

        assertThat(content).extractingJsonPathNumberValue("$.id").isEqualTo(100);
        assertThat(content).extractingJsonPathStringValue("$.start").isEqualTo("2025-01-01T10:00:00");
        assertThat(content).extractingJsonPathStringValue("$.end").isEqualTo("2025-01-02T10:00:00");
        assertThat(content).extractingJsonPathStringValue("$.status").isEqualTo("WAITING");
        assertThat(content).extractingJsonPathNumberValue("$.item.id").isEqualTo(5);
        assertThat(content).extractingJsonPathStringValue("$.item.name").isEqualTo("Дрель");
        assertThat(content).extractingJsonPathNumberValue("$.booker.id").isEqualTo(1);
    }
}
