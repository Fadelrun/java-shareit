package ru.practicum.shareit.booking;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.practicum.shareit.booking.dto.BookingDto;
import ru.practicum.shareit.booking.dto.BookingRequestDto;
import ru.practicum.shareit.exception.NotFoundException;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookingController.class)
class BookingControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockBean private BookingService bookingService;

    @Test
    void create_shouldReturn201() throws Exception {
        BookingDto response = new BookingDto();
        response.setId(100L);
        response.setStatus(BookingStatus.WAITING);
        when(bookingService.create(any(), any())).thenReturn(response);

        BookingRequestDto request = new BookingRequestDto();
        request.setItemId(5L);
        request.setStart(LocalDateTime.now().plusDays(1));
        request.setEnd(LocalDateTime.now().plusDays(2));

        mockMvc.perform(post("/bookings")
                        .header("X-Sharer-User-Id", 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(100))
                .andExpect(jsonPath("$.status").value("WAITING"));
    }

    @Test
    void create_shouldReturn400_whenValidationFails() throws Exception {
        BookingRequestDto request = new BookingRequestDto();

        mockMvc.perform(post("/bookings")
                        .header("X-Sharer-User-Id", 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getById_shouldReturn404_whenNotFound() throws Exception {
        when(bookingService.getById(1L, 999L))
                .thenThrow(new NotFoundException("Бронь не найдена"));

        mockMvc.perform(get("/bookings/999")
                        .header("X-Sharer-User-Id", 1))
                .andExpect(status().isNotFound());
    }

    @Test
    void approve_shouldReturn200() throws Exception {
        BookingDto response = new BookingDto();
        response.setId(10L);
        response.setStatus(BookingStatus.APPROVED);
        when(bookingService.approve(any(), any(), any())).thenReturn(response);

        mockMvc.perform(patch("/bookings/10")
                        .header("X-Sharer-User-Id", 1)
                        .param("approved", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));
    }

    @Test
    void getAllByBooker_shouldReturn200() throws Exception {
        BookingDto booking = new BookingDto();
        booking.setId(100L);
        booking.setStatus(BookingStatus.WAITING);
        when(bookingService.getAllByBooker(1L, BookingState.ALL))
                .thenReturn(List.of(booking));

        mockMvc.perform(get("/bookings")
                        .header("X-Sharer-User-Id", 1)
                        .param("state", "ALL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(100));
    }

    @Test
    void getAllByBooker_shouldUseDefaultStateAll() throws Exception {
        BookingDto booking = new BookingDto();
        booking.setId(100L);
        when(bookingService.getAllByBooker(1L, BookingState.ALL))
                .thenReturn(List.of(booking));

        mockMvc.perform(get("/bookings")
                        .header("X-Sharer-User-Id", 1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void getAllByOwner_shouldReturn200() throws Exception {
        BookingDto booking = new BookingDto();
        booking.setId(100L);
        booking.setStatus(BookingStatus.APPROVED);
        when(bookingService.getAllByOwner(2L, BookingState.ALL))
                .thenReturn(List.of(booking));

        mockMvc.perform(get("/bookings/owner")
                        .header("X-Sharer-User-Id", 2)
                        .param("state", "ALL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].status").value("APPROVED"));
    }

    @Test
    void getAllByOwner_shouldReturn400_whenInvalidState() throws Exception {
        mockMvc.perform(get("/bookings/owner")
                        .header("X-Sharer-User-Id", 2)
                        .param("state", "FOO"))
                .andExpect(status().isBadRequest());
    }
}