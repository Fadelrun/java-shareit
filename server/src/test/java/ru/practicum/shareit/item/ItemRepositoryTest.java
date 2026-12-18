package ru.practicum.shareit.item;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.UserRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class ItemRepositoryTest {

    @Autowired private ItemRepository itemRepository;
    @Autowired private UserRepository userRepository;

    @Test
    void findByOwnerId_shouldReturnOwnerItems() {
        User owner = new User();
        owner.setName("Иван");
        owner.setEmail("ivan@mail.ru");
        owner = userRepository.save(owner);

        Item item1 = new Item();
        item1.setName("Дрель");
        item1.setDescription("Мощная");
        item1.setAvailable(true);
        item1.setOwner(owner);
        itemRepository.save(item1);

        Item item2 = new Item();
        item2.setName("Молоток");
        item2.setDescription("Тяжёлый");
        item2.setAvailable(true);
        item2.setOwner(owner);
        itemRepository.save(item2);

        List<Item> items = itemRepository.findByOwnerId(owner.getId());
        assertEquals(2, items.size());
    }

    @Test
    void searchAvailable_shouldReturnOnlyAvailable() {
        User owner = new User();
        owner.setName("Иван");
        owner.setEmail("ivan@mail.ru");
        owner = userRepository.save(owner);

        Item available = new Item();
        available.setName("Дрель");
        available.setDescription("Мощная");
        available.setAvailable(true);
        available.setOwner(owner);
        itemRepository.save(available);

        Item unavailable = new Item();
        unavailable.setName("Дрель");
        unavailable.setDescription("Старая");
        unavailable.setAvailable(false);
        unavailable.setOwner(owner);
        itemRepository.save(unavailable);

        List<Item> found = itemRepository.searchAvailable("дрель");
        assertEquals(1, found.size());
        assertTrue(found.get(0).getAvailable());
    }
}