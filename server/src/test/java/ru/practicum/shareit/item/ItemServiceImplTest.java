package ru.practicum.shareit.item;

import jakarta.validation.ValidationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.practicum.shareit.booking.BookingRepository;
import ru.practicum.shareit.booking.BookingStatus;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.request.ItemRequest;
import ru.practicum.shareit.request.ItemRequestRepository;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.UserRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ItemServiceImplTest {
    @Mock private ItemRepository itemRepository;
    @Mock private UserRepository userRepository;
    @Mock
    private BookingRepository bookingRepository;
    @Mock private CommentRepository commentRepository;
    @Mock private ItemRequestRepository requestRepository;

    @InjectMocks
    private ItemServiceImpl itemService;

    private User user(Long id) {
        User u = new User();
        u.setId(id);
        u.setName("Иван");
        return u;
    }

    @Test
    void create_shouldCreateItem() {
        User owner = user(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(itemRepository.save(any())).thenAnswer(inv -> {
            Item i = inv.getArgument(0);
            i.setId(5L);
            return i;
        });

        ItemDto dto = new ItemDto();
        dto.setName("Дрель");
        dto.setDescription("Мощная");
        dto.setAvailable(true);

        ItemDto result = itemService.create(1L, dto);
        assertEquals("Дрель", result.getName());
        assertEquals(5L, result.getId());
    }

    @Test
    void create_shouldThrowNotFound_whenUserNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> itemService.create(1L, new ItemDto()));
    }

    @Test
    void update_shouldUpdateItem() {
        User owner = user(1L);
        Item item = new Item();
        item.setId(5L);
        item.setOwner(owner);
        item.setName("Старое");

        when(itemRepository.findById(5L)).thenReturn(Optional.of(item));
        when(itemRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ItemDto dto = new ItemDto();
        dto.setName("Новое");

        ItemDto result = itemService.update(1L, 5L, dto);
        assertEquals("Новое", result.getName());
    }

    @Test
    void update_shouldThrow404_whenNotOwner() {
        Item item = new Item();
        item.setId(5L);
        item.setOwner(user(1L));

        when(itemRepository.findById(5L)).thenReturn(Optional.of(item));

        assertThrows(NotFoundException.class, () -> itemService.update(999L, 5L, new ItemDto()));
    }

    @Test
    void getById_shouldReturnItem_forOwner() {
        Item item = new Item();
        item.setId(5L);
        item.setOwner(user(1L));

        when(itemRepository.findById(5L)).thenReturn(Optional.of(item));
        when(commentRepository.findAllByItemIdOrderByCreatedDesc(5L)).thenReturn(List.of());
        when(bookingRepository.findAllByItemIdAndStatusOrderByStartAsc(5L, BookingStatus.APPROVED))
                .thenReturn(List.of());

        ItemDto result = itemService.getById(5L, 1L);
        assertNotNull(result);
        assertNull(result.getLastBooking());
        assertNull(result.getNextBooking());
    }

    @Test
    void getById_shouldThrow404_whenNotFound() {
        when(itemRepository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> itemService.getById(999L, 1L));
    }

    @Test
    void getAllByOwner_shouldReturnItems() {
        Item item = new Item();
        item.setId(5L);
        item.setOwner(user(1L));

        when(itemRepository.findByOwnerId(1L)).thenReturn(List.of(item));
        when(commentRepository.findAllByItemIdInOrderByCreatedDesc(List.of(5L))).thenReturn(List.of());
        when(bookingRepository.findAllApprovedByOwnerId(1L)).thenReturn(List.of());

        List<ItemDto> result = itemService.getAllByOwner(1L);
        assertEquals(1, result.size());
    }

    @Test
    void search_shouldReturnEmpty_whenTextBlank() {
        assertEquals(0, itemService.search("").size());
        assertEquals(0, itemService.search("   ").size());
        assertEquals(0, itemService.search(null).size());
    }

    @Test
    void search_shouldReturnItems() {
        Item item = new Item();
        item.setId(5L);
        item.setName("Дрель");

        User owner = new User();
        owner.setId(2L);
        item.setOwner(owner);

        when(itemRepository.searchAvailable("дрель")).thenReturn(List.of(item));

        List<ItemDto> result = itemService.search("дрель");
        assertEquals(1, result.size());
    }

    @Test
    void addComment_shouldAddComment() {
        User author = user(1L);
        Item item = new Item();
        item.setId(5L);

        when(itemRepository.findById(5L)).thenReturn(Optional.of(item));
        when(userRepository.findById(1L)).thenReturn(Optional.of(author));
        when(bookingRepository.existsByBookerIdAndItemIdAndStatusAndEndBefore(
                any(), any(), any(), any())).thenReturn(true);
        when(commentRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        CommentDto dto = new CommentDto();
        dto.setText("Отличная дрель");

        CommentDto result = itemService.addComment(1L, 5L, dto);
        assertEquals("Отличная дрель", result.getText());
        assertEquals("Иван", result.getAuthorName());
    }

    @Test
    void addComment_shouldThrowValidation_whenNoCompletedBooking() {
        when(itemRepository.findById(5L)).thenReturn(Optional.of(new Item()));
        when(userRepository.findById(1L)).thenReturn(Optional.of(user(1L)));
        when(bookingRepository.existsByBookerIdAndItemIdAndStatusAndEndBefore(
                any(), any(), any(), any())).thenReturn(false);

        CommentDto dto = new CommentDto();
        dto.setText("Отличная дрель");

        assertThrows(ValidationException.class, () -> itemService.addComment(1L, 5L, dto));
    }

    @Test
    void addComment_shouldThrowNotFound_whenItemNotFound() {
        when(itemRepository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class,
                () -> itemService.addComment(1L, 999L, new CommentDto()));
    }

    @Test
    void create_shouldCreateItemWithExistingRequest() {
        User owner = user(1L);
        ItemRequest request = new ItemRequest();
        request.setId(10L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(requestRepository.findById(10L)).thenReturn(Optional.of(request));
        when(itemRepository.save(any())).thenAnswer(inv -> {
            Item i = inv.getArgument(0);
            i.setId(5L);
            return i;
        });

        ItemDto dto = new ItemDto();
        dto.setName("Дрель");
        dto.setDescription("Мощная");
        dto.setAvailable(true);
        dto.setRequestId(10L);

        ItemDto result = itemService.create(1L, dto);

        assertEquals("Дрель", result.getName());

        ArgumentCaptor<Item> savedItem = ArgumentCaptor.forClass(Item.class);
        verify(itemRepository).save(savedItem.capture());
        assertSame(request, savedItem.getValue().getRequest());
    }

    @Test
    void create_shouldThrowNotFound_whenRequestNotFound() {
        User owner = user(1L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(requestRepository.findById(999L)).thenReturn(Optional.empty());

        ItemDto dto = new ItemDto();
        dto.setName("Дрель");
        dto.setDescription("Мощная");
        dto.setAvailable(true);
        dto.setRequestId(999L);

        assertThrows(NotFoundException.class, () -> itemService.create(1L, dto));
    }

    @Test
    void getAllByOwner_shouldReturnEmpty_whenNoItems() {
        when(itemRepository.findByOwnerId(1L)).thenReturn(List.of());

        List<ItemDto> result = itemService.getAllByOwner(1L);

        assertTrue(result.isEmpty());
    }

    @Test
    void getById_shouldNotReturnBookings_forStranger() {
        Item item = new Item();
        item.setId(5L);
        item.setOwner(user(1L));

        when(itemRepository.findById(5L)).thenReturn(Optional.of(item));
        when(commentRepository.findAllByItemIdOrderByCreatedDesc(5L)).thenReturn(List.of());

        ItemDto result = itemService.getById(5L, 999L);

        assertNotNull(result);
        assertNull(result.getLastBooking());
        assertNull(result.getNextBooking());
        assertNotNull(result.getComments());
    }
}
