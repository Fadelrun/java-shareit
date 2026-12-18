package ru.practicum.shareit.booking;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import ru.practicum.shareit.item.ItemRepository;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.UserRepository;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class BookingRepositoryTest {

    @Autowired private BookingRepository bookingRepository;
    @Autowired private ItemRepository itemRepository;
    @Autowired private UserRepository userRepository;

    private User saveUser(String name, String email) {
        User u = new User();
        u.setName(name);
        u.setEmail(email);
        return userRepository.save(u);
    }

    private Item saveItem(User owner) {
        Item i = new Item();
        i.setName("Дрель");
        i.setDescription("Мощная");
        i.setAvailable(true);
        i.setOwner(owner);
        return itemRepository.save(i);
    }

    @Test
    void findAllByBookerId_shouldReturnBookings() {
        User owner = saveUser("Владелец", "owner@mail.ru");
        User booker = saveUser("Арендатор", "booker@mail.ru");
        Item item = saveItem(owner);

        Booking booking = new Booking();
        booking.setStart(LocalDateTime.now().plusDays(1));
        booking.setEnd(LocalDateTime.now().plusDays(2));
        booking.setItem(item);
        booking.setBooker(booker);
        booking.setStatus(BookingStatus.WAITING);
        bookingRepository.save(booking);

        List<Booking> result = bookingRepository.findAllByBookerId(booker.getId());
        assertEquals(1, result.size());
    }

    @Test
    void existsOverlappingBooking_shouldReturnTrue_whenOverlap() {
        User owner = saveUser("Владелец", "owner@mail.ru");
        User booker = saveUser("Арендатор", "booker@mail.ru");
        Item item = saveItem(owner);

        LocalDateTime now = LocalDateTime.now();
        Booking existing = new Booking();
        existing.setStart(now.plusDays(1));
        existing.setEnd(now.plusDays(3));
        existing.setItem(item);
        existing.setBooker(booker);
        existing.setStatus(BookingStatus.APPROVED);
        bookingRepository.save(existing);

        boolean overlaps = bookingRepository.existsOverlappingBooking(
                item.getId(), now.plusDays(2), now.plusDays(4));
        assertTrue(overlaps);
    }

    @Test
    void existsOverlappingBooking_shouldReturnFalse_whenNoOverlap() {
        User owner = saveUser("Владелец", "owner@mail.ru");
        User booker = saveUser("Арендатор", "booker@mail.ru");
        Item item = saveItem(owner);

        LocalDateTime now = LocalDateTime.now();
        Booking existing = new Booking();
        existing.setStart(now.plusDays(1));
        existing.setEnd(now.plusDays(2));
        existing.setItem(item);
        existing.setBooker(booker);
        existing.setStatus(BookingStatus.APPROVED);
        bookingRepository.save(existing);

        boolean overlaps = bookingRepository.existsOverlappingBooking(
                item.getId(), now.plusDays(5), now.plusDays(6));
        assertFalse(overlaps);
    }
}