package ru.practicum.shareit.booking;

import jakarta.validation.ValidationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.practicum.shareit.booking.dto.BookingDto;
import ru.practicum.shareit.booking.dto.BookingRequestDto;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.item.ItemRepository;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.UserRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookingServiceImplTest {
    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private ItemRepository itemRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private BookingServiceImpl bookingService;

    private User user(Long id) {
        User u = new User();
        u.setId(id);
        return u;
    }

    private Item item(Long id, User owner, boolean available) {
        Item i = new Item();
        i.setId(id);
        i.setOwner(owner);
        i.setAvailable(available);
        return i;
    }

    private Booking booking(long id, BookingStatus status, LocalDateTime start, LocalDateTime end) {
        Booking booking = new Booking();
        booking.setId(id);
        booking.setStatus(status);
        booking.setStart(start);
        booking.setEnd(end);
        booking.setItem(item(5L, user(2L), true));
        booking.setBooker(user(1L));
        return booking;
    }

    @Test
    void create_shouldCreateBooking() {
        User booker = user(1L);
        User owner = user(2L);
        Item item = item(5L, owner, true);

        when(userRepository.findById(1L)).thenReturn(Optional.of(booker));
        when(itemRepository.findById(5L)).thenReturn(Optional.of(item));
        when(bookingRepository.existsOverlappingBooking(any(), any(), any())).thenReturn(false);
        when(bookingRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        BookingRequestDto dto = new BookingRequestDto();
        dto.setItemId(5L);
        dto.setStart(LocalDateTime.now().plusDays(1));
        dto.setEnd(LocalDateTime.now().plusDays(2));

        BookingDto result = bookingService.create(1L, dto);

        assertNotNull(result);
        assertEquals(BookingStatus.WAITING, result.getStatus());
        verify(bookingRepository).save(any());
    }

    @Test
    void create_shouldThrowNotFound_whenUserNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> bookingService.create(1L, new BookingRequestDto()));
    }

    @Test
    void create_shouldThrowNotFound_whenItemNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user(1L)));
        when(itemRepository.findById(5L)).thenReturn(Optional.empty());

        BookingRequestDto dto = new BookingRequestDto();
        dto.setItemId(5L);

        assertThrows(NotFoundException.class, () -> bookingService.create(1L, dto));
    }

    @Test
    void create_shouldThrowValidation_whenItemNotAvailable() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user(1L)));
        when(itemRepository.findById(5L)).thenReturn(Optional.of(item(5L, user(2L), false)));

        BookingRequestDto dto = new BookingRequestDto();
        dto.setItemId(5L);

        assertThrows(ValidationException.class, () -> bookingService.create(1L, dto));
    }

    @Test
    void create_shouldThrowValidation_whenStartInPast() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user(1L)));
        when(itemRepository.findById(5L)).thenReturn(Optional.of(item(5L, user(2L), true)));

        BookingRequestDto dto = new BookingRequestDto();
        dto.setItemId(5L);
        dto.setStart(LocalDateTime.now().minusDays(1));
        dto.setEnd(LocalDateTime.now().plusDays(1));

        assertThrows(ValidationException.class, () -> bookingService.create(1L, dto));
    }

    @Test
    void create_shouldThrowValidation_whenStartAfterEnd() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user(1L)));
        when(itemRepository.findById(5L)).thenReturn(Optional.of(item(5L, user(2L), true)));

        BookingRequestDto dto = new BookingRequestDto();
        dto.setItemId(5L);
        dto.setStart(LocalDateTime.now().plusDays(2));
        dto.setEnd(LocalDateTime.now().plusDays(1));

        assertThrows(ValidationException.class, () -> bookingService.create(1L, dto));
    }

    @Test
    void create_shouldThrowValidation_whenOwnItem() {
        User sameUser = user(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(sameUser));
        when(itemRepository.findById(5L)).thenReturn(Optional.of(item(5L, sameUser, true)));

        BookingRequestDto dto = new BookingRequestDto();
        dto.setItemId(5L);
        dto.setStart(LocalDateTime.now().plusDays(1));
        dto.setEnd(LocalDateTime.now().plusDays(2));

        assertThrows(ValidationException.class, () -> bookingService.create(1L, dto));
    }

    @Test
    void create_shouldThrowValidation_whenOverlapping() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user(1L)));
        when(itemRepository.findById(5L)).thenReturn(Optional.of(item(5L, user(2L), true)));
        when(bookingRepository.existsOverlappingBooking(any(), any(), any())).thenReturn(true);

        BookingRequestDto dto = new BookingRequestDto();
        dto.setItemId(5L);
        dto.setStart(LocalDateTime.now().plusDays(1));
        dto.setEnd(LocalDateTime.now().plusDays(2));

        assertThrows(ValidationException.class, () -> bookingService.create(1L, dto));
    }

    @Test
    void approve_shouldApproveBooking() {
        User owner = user(2L);
        Item item = item(5L, owner, true);
        Booking booking = new Booking();
        booking.setId(10L);
        booking.setBooker(user(1L));
        booking.setItem(item);
        booking.setStatus(BookingStatus.WAITING);

        when(bookingRepository.findById(10L)).thenReturn(Optional.of(booking));
        when(bookingRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        BookingDto result = bookingService.approve(2L, 10L, true);

        assertEquals(BookingStatus.APPROVED, result.getStatus());
    }

    @Test
    void approve_shouldRejectBooking() {
        User owner = user(2L);
        Booking booking = new Booking();
        booking.setId(10L);
        booking.setBooker(user(1L));
        booking.setItem(item(5L, owner, true));
        booking.setStatus(BookingStatus.WAITING);

        when(bookingRepository.findById(10L)).thenReturn(Optional.of(booking));
        when(bookingRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        BookingDto result = bookingService.approve(2L, 10L, false);
        assertEquals(BookingStatus.REJECTED, result.getStatus());
    }

    @Test
    void approve_shouldThrow_whenNotOwner() {
        Booking booking = new Booking();
        booking.setId(10L);
        booking.setItem(item(5L, user(2L), true));
        booking.setStatus(BookingStatus.WAITING);

        when(bookingRepository.findById(10L)).thenReturn(Optional.of(booking));

        assertThrows(ValidationException.class, () -> bookingService.approve(999L, 10L, true));
    }

    @Test
    void approve_shouldThrow_whenAlreadyProcessed() {
        Booking booking = new Booking();
        booking.setId(10L);
        booking.setItem(item(5L, user(2L), true));
        booking.setStatus(BookingStatus.APPROVED);

        when(bookingRepository.findById(10L)).thenReturn(Optional.of(booking));

        assertThrows(ValidationException.class, () -> bookingService.approve(2L, 10L, true));
    }

    @Test
    void getById_shouldReturnBooking_forBooker() {
        User booker = user(1L);
        User owner = user(2L);
        Booking booking = new Booking();
        booking.setId(10L);
        booking.setItem(item(5L, owner, true));
        booking.setBooker(booker);

        when(bookingRepository.findById(10L)).thenReturn(Optional.of(booking));

        BookingDto result = bookingService.getById(1L, 10L);
        assertNotNull(result);
    }

    @Test
    void getById_shouldThrow404_whenStranger() {
        Booking booking = new Booking();
        booking.setId(10L);
        booking.setItem(item(5L, user(2L), true));
        booking.setBooker(user(1L));

        when(bookingRepository.findById(10L)).thenReturn(Optional.of(booking));

        assertThrows(NotFoundException.class, () -> bookingService.getById(999L, 10L));
    }

    @Test
    void getAllByBooker_shouldFilterByState() {
        Booking waiting = new Booking();
        waiting.setStatus(BookingStatus.WAITING);
        waiting.setStart(LocalDateTime.now().plusDays(1));
        waiting.setEnd(LocalDateTime.now().plusDays(2));
        waiting.setItem(item(5L, user(2L), true));
        waiting.setBooker(user(1L));

        Booking approved = new Booking();
        approved.setStatus(BookingStatus.APPROVED);
        approved.setStart(LocalDateTime.now().plusDays(1));
        approved.setEnd(LocalDateTime.now().plusDays(2));
        approved.setItem(item(5L, user(2L), true));
        approved.setBooker(user(1L));

        when(bookingRepository.findAllByBookerId(1L)).thenReturn(List.of(waiting, approved));

        List<BookingDto> result = bookingService.getAllByBooker(1L, BookingState.WAITING);
        assertEquals(1, result.size());
        assertEquals(BookingStatus.WAITING, result.get(0).getStatus());
    }

    @Test
    void getAllByOwner_shouldReturnAll() {
        Booking booking = new Booking();
        booking.setStatus(BookingStatus.APPROVED);
        booking.setStart(LocalDateTime.now().plusDays(1));
        booking.setEnd(LocalDateTime.now().plusDays(2));
        booking.setItem(item(5L, user(2L), true));
        booking.setBooker(user(1L));

        when(userRepository.existsById(2L)).thenReturn(true);
        when(bookingRepository.findAllByOwnerId(2L)).thenReturn(List.of(booking));

        List<BookingDto> result = bookingService.getAllByOwner(2L, BookingState.ALL);
        assertEquals(1, result.size());
    }

    @Test
    void getAllByBooker_shouldFilterFuture() {
        LocalDateTime now = LocalDateTime.now();

        Booking future = booking(10L, BookingStatus.APPROVED, now.plusDays(2), now.plusDays(3));
        Booking current = booking(20L, BookingStatus.APPROVED, now.minusDays(1), now.plusDays(1));

        when(bookingRepository.findAllByBookerId(1L)).thenReturn(List.of(future, current));

        List<BookingDto> result = bookingService.getAllByBooker(1L, BookingState.FUTURE);

        assertEquals(1, result.size());
        assertEquals(future.getId(), result.get(0).getId());
    }

    @Test
    void getAllByBooker_shouldFilterPast() {
        LocalDateTime now = LocalDateTime.now();

        Booking past = booking(10L, BookingStatus.APPROVED, now.minusDays(3), now.minusDays(2));
        Booking future = booking(20L, BookingStatus.APPROVED, now.plusDays(1), now.plusDays(2));

        when(bookingRepository.findAllByBookerId(1L)).thenReturn(List.of(past, future));

        List<BookingDto> result = bookingService.getAllByBooker(1L, BookingState.PAST);

        assertEquals(1, result.size());
        assertEquals(past.getId(), result.get(0).getId());
    }

    @Test
    void getAllByBooker_shouldFilterCurrent() {
        LocalDateTime now = LocalDateTime.now();

        Booking current = booking(10L, BookingStatus.APPROVED, now.minusDays(1), now.plusDays(1));
        Booking waitingCurrent = booking(20L, BookingStatus.WAITING, now.minusDays(1), now.plusDays(1));

        when(bookingRepository.findAllByBookerId(1L)).thenReturn(List.of(current, waitingCurrent));

        List<BookingDto> result = bookingService.getAllByBooker(1L, BookingState.CURRENT);

        assertEquals(1, result.size());
        assertEquals(BookingStatus.APPROVED, result.get(0).getStatus());
    }

    @Test
    void getAllByBooker_shouldFilterRejected() {
        LocalDateTime now = LocalDateTime.now();
        Booking rejected = booking(10L, BookingStatus.REJECTED, now.plusDays(1), now.plusDays(2));
        Booking approved = booking(20L, BookingStatus.APPROVED, now.plusDays(1), now.plusDays(2));

        when(bookingRepository.findAllByBookerId(1L)).thenReturn(List.of(rejected, approved));

        List<BookingDto> result = bookingService.getAllByBooker(1L, BookingState.REJECTED);

        assertEquals(1, result.size());
        assertEquals(BookingStatus.REJECTED, result.get(0).getStatus());
    }
}
