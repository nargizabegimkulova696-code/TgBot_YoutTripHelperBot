package org.example.task5.storageTest;

import org.example.command.places.Place;
import org.example.storage.favourites.FavouritePlace;
import org.example.storage.favourites.UserFavouriteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;

import org.junit.jupiter.api.Assertions;

/**
 * Проверяет контракт тестового хранилища избранных мест
 */
class FakeFavouriteStorageTest {

    /**
     * Хранилище избранных мест для текущего теста
     */
    private UserFavouriteRepository storage;

    /**
     * Создаёт хранилище с местами двух чатов в разных городах и категориях
     */
    @BeforeEach
    void setUp() throws SQLException {
        storage = new FakeFavouriteStorage();
        storage.addFavourite(1L, "Казань", "food", new Place("Кафе 1", "ул. Ленина, 1"));
        storage.addFavourite(2L, "Казань", "food", new Place("Кафе 2", "ул. Ленина, 2"));
        storage.addFavourite(1L, "Казань", "culture", new Place("Музей", "ул. Мира, 3"));
        storage.addFavourite(1L, "Москва", "food", new Place("Кафе 3", "ул. Мира, 4"));
    }

    /**
     * Возвращает названия избранных мест в порядке выдачи
     */
    private List<String> namesOf(List<FavouritePlace> places) {
        return places.stream().map(FavouritePlace::getName).toList();
    }

    /**
     * Добавление сохраняет город, категорию, название и адрес места
     */
    @Test
    void testAddFavourite() throws SQLException {
        boolean added = storage.addFavourite(1L, "Москва", "attractions",
                new Place("Парк", "ул. Мира, 5"));

        Assertions.assertTrue(added);
        List<FavouritePlace> saved = storage.getFavourites(1L, "attractions");
        Assertions.assertEquals(1, saved.size());
        FavouritePlace place = saved.getFirst();
        Assertions.assertEquals("Москва", place.getCity());
        Assertions.assertEquals("attractions", place.getCategory());
        Assertions.assertEquals("Парк", place.getName());
        Assertions.assertEquals("ул. Мира, 5", place.getAddress());
    }

    /**
     * Повторное добавление того же места возвращает false и сохраняет исходный список
     */
    @Test
    void testRejectDuplicateFavourite() throws SQLException {
        boolean added = storage.addFavourite(1L, "Казань", "food",
                new Place("Кафе 1", "ул. Ленина, 1"));

        Assertions.assertFalse(added);
        Assertions.assertEquals(List.of("Кафе 1", "Кафе 3"), namesOf(storage.getFavourites(1L, "food")));
    }

    /**
     * Одинаковые название и адрес допустимы в другом городе, категории или чате
     */
    @Test
    void testAllowSamePlaceInDifferentContexts() throws SQLException {
        Place place = new Place("Кафе 1", "ул. Ленина, 1");

        Assertions.assertTrue(storage.addFavourite(1L, "Москва", "food", place));
        Assertions.assertTrue(storage.addFavourite(1L, "Казань", "culture", place));
        Assertions.assertTrue(storage.addFavourite(2L, "Казань", "food", place));

        List<FavouritePlace> food = storage.getFavourites(1L, "food");
        Assertions.assertEquals(List.of("Кафе 1", "Кафе 3", "Кафе 1"), namesOf(food));
        Assertions.assertEquals("Москва", food.getLast().getCity());
        Assertions.assertEquals(List.of("Музей", "Кафе 1"), namesOf(storage.getFavourites(1L, "culture")));
        Assertions.assertEquals(List.of("Кафе 2", "Кафе 1"), namesOf(storage.getFavourites(2L, "food")));
    }

    /**
     * Выборка возвращает места нужного чата и категории в порядке добавления
     */
    @Test
    void testGetFavouritesByChatAndCategory() throws SQLException {
        Assertions.assertEquals(List.of("Кафе 1", "Кафе 3"), namesOf(storage.getFavourites(1L, "food")));
        Assertions.assertEquals(List.of("Музей"), namesOf(storage.getFavourites(1L, "culture")));
        Assertions.assertEquals(List.of("Кафе 2"), namesOf(storage.getFavourites(2L, "food")));
        Assertions.assertTrue(storage.getFavourites(3L, "food").isEmpty());
        Assertions.assertTrue(storage.getFavourites(1L, "attractions").isEmpty());
    }

    /**
     * Попытка удалить чужую запись возвращает false и сохраняет списки обоих чатов
     */
    @Test
    void testDeleteAnotherChatFavourite() throws SQLException {
        long favouriteId = storage.getFavourites(1L, "food").getFirst().getId();

        Assertions.assertFalse(storage.deleteFavourite(2L, favouriteId));
        Assertions.assertEquals(List.of("Кафе 1", "Кафе 3"), namesOf(storage.getFavourites(1L, "food")));
        Assertions.assertEquals(List.of("Кафе 2"), namesOf(storage.getFavourites(2L, "food")));
    }

    /**
     * Владелец удаляет свою запись, а повторное удаление возвращает false
     */
    @Test
    void testDeleteOwnFavourite() throws SQLException {
        long favouriteId = storage.getFavourites(1L, "food").getFirst().getId();

        Assertions.assertTrue(storage.deleteFavourite(1L, favouriteId));
        Assertions.assertEquals(List.of("Кафе 3"), namesOf(storage.getFavourites(1L, "food")));
        Assertions.assertEquals(List.of("Кафе 2"), namesOf(storage.getFavourites(2L, "food")));
        Assertions.assertFalse(storage.deleteFavourite(1L, favouriteId));
    }
}