package ru.practicum.shareit.item;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;
import ru.practicum.shareit.item.dto.ItemDto;

import static org.assertj.core.api.Assertions.assertThat;

@JsonTest
class ItemDtoJsonTest {

    @Autowired private JacksonTester<ItemDto> json;

    @Test
    void testSerialize() throws Exception {
        ItemDto dto = new ItemDto();
        dto.setId(5L);
        dto.setName("Дрель");
        dto.setDescription("Мощная");
        dto.setAvailable(true);
        dto.setOwnerId(1L);

        assertThat(json.write(dto))
                .hasJsonPathNumberValue("$.id", 5)
                .hasJsonPathStringValue("$.name", "Дрель")
                .hasJsonPathBooleanValue("$.available", true)
                .hasJsonPathNumberValue("$.ownerId", 1);
    }
}