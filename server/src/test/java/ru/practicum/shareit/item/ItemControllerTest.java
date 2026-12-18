package ru.practicum.shareit.item;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.dto.ItemDto;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ItemController.class)
class ItemControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockBean private ItemService itemService;

    @Test
    void create_shouldReturn201() throws Exception {
        ItemDto response = new ItemDto();
        response.setId(5L);
        response.setName("Дрель");
        when(itemService.create(any(), any())).thenReturn(response);

        ItemDto request = new ItemDto();
        request.setName("Дрель");
        request.setDescription("Мощная");
        request.setAvailable(true);

        mockMvc.perform(post("/items")
                        .header("X-Sharer-User-Id", 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(5));
    }

    @Test
    void search_shouldReturnList() throws Exception {
        when(itemService.search("дрель")).thenReturn(List.of(new ItemDto()));

        mockMvc.perform(get("/items/search").param("text", "дрель"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void getAllByOwner_shouldReturnList() throws Exception {
        when(itemService.getAllByOwner(1L)).thenReturn(List.of(new ItemDto()));

        mockMvc.perform(get("/items")
                        .header("X-Sharer-User-Id", 1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void getById_shouldReturn200() throws Exception {
        ItemDto response = new ItemDto();
        response.setId(5L);
        response.setName("Дрель");
        when(itemService.getById(5L, 1L)).thenReturn(response);

        mockMvc.perform(get("/items/5")
                        .header("X-Sharer-User-Id", 1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.name").value("Дрель"));
    }

    @Test
    void getById_shouldReturn404_whenNotFound() throws Exception {
        when(itemService.getById(999L, 1L))
                .thenThrow(new NotFoundException("Вещь не найдена"));

        mockMvc.perform(get("/items/999")
                        .header("X-Sharer-User-Id", 1))
                .andExpect(status().isNotFound());
    }

    @Test
    void update_shouldReturn200() throws Exception {
        ItemDto response = new ItemDto();
        response.setId(5L);
        response.setName("Новое имя");
        when(itemService.update(any(), any(), any())).thenReturn(response);

        ItemDto request = new ItemDto();
        request.setName("Новое имя");

        mockMvc.perform(patch("/items/5")
                        .header("X-Sharer-User-Id", 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Новое имя"));
    }

    @Test
    void addComment_shouldReturn200() throws Exception {
        CommentDto response = new CommentDto();
        response.setId(1L);
        response.setText("Отличная дрель");
        response.setAuthorName("Иван");
        when(itemService.addComment(any(), any(), any())).thenReturn(response);

        CommentDto request = new CommentDto();
        request.setText("Отличная дрель");

        mockMvc.perform(post("/items/5/comment")
                        .header("X-Sharer-User-Id", 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.text").value("Отличная дрель"))
                .andExpect(jsonPath("$.authorName").value("Иван"));
    }

    @Test
    void addComment_shouldReturn400_whenTextBlank() throws Exception {
        CommentDto request = new CommentDto();
        request.setText("");

        mockMvc.perform(post("/items/5/comment")
                        .header("X-Sharer-User-Id", 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
