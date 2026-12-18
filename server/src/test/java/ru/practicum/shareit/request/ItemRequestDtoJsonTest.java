package ru.practicum.shareit.request;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;
import ru.practicum.shareit.request.dto.ItemRequestDto;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@JsonTest
class ItemRequestDtoJsonTest {

    @Autowired private JacksonTester<ItemRequestDto> json;

    @Test
    void testSerialize() throws Exception {
        ItemRequestDto dto = new ItemRequestDto();
        dto.setId(10L);
        dto.setDescription("Нужна дрель");
        dto.setCreated(LocalDateTime.of(2025, 1, 1, 10, 0));
        dto.setItems(List.of());

        assertThat(json.write(dto))
                .hasJsonPathNumberValue("$.id", 10)
                .hasJsonPathStringValue("$.description", "Нужна дрель")
                .hasJsonPathStringValue("$.created", "2025-01-01T10:00:00")
                .hasJsonPathArrayValue("$.items");
    }
}