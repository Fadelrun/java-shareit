package ru.practicum.shareit.item;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;
import ru.practicum.shareit.item.dto.CommentDto;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@JsonTest
class CommentDtoJsonTest {

    @Autowired private JacksonTester<CommentDto> json;

    @Test
    void testSerialize() throws Exception {
        CommentDto dto = new CommentDto();
        dto.setId(1L);
        dto.setText("Отличная дрель");
        dto.setAuthorName("Иван");
        dto.setCreated(LocalDateTime.of(2025, 1, 1, 12, 0));

        assertThat(json.write(dto))
                .hasJsonPathNumberValue("$.id", 1)
                .hasJsonPathStringValue("$.text", "Отличная дрель")
                .hasJsonPathStringValue("$.authorName", "Иван")
                .hasJsonPathStringValue("$.created", "2025-01-01T12:00:00");
    }
}