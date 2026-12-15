package org.example.server;

import org.example.command.places.Place;
import org.example.handler.command.categoryByPlaces.AttractionsHandler;
import org.example.handler.command.categoryByPlaces.CultureHandler;
import org.example.handler.command.categoryByPlaces.FoodHandler;
import org.example.storage.favourites.FavouritePlace;
import org.example.storage.favourites.FavouritesTitle;
import org.example.storage.favourites.UserFavouriteRepository;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Сервис для запросов к бд, обработки ответов от бд
 */
public class FavouritesService {
    /**
     * В базе данных хранится избранное пользователей
     */
    private final UserFavouriteRepository storage;

    /**
     * Соединение с бд
     *
     * @param storage - бд, к которой сервис отправляет запросы
     */
    public FavouritesService(UserFavouriteRepository storage) {
        this.storage = storage;
    }

    /**
     * Возврат всех мест пользователя по категории
     *
     * @param chatId   - идентификатор пользователя
     * @param category - выбранная категория
     */
    private List<FavouritePlace> getPlaces(long chatId, String category) {
        try {
            return storage.getFavourites(chatId, category);
        } catch (SQLException e) {
            return List.of();
        }
    }

    /**
     * Возврат всех мест пользователя по всем категориям
     *
     * @param chatId - идентификатор пользователя
     */
    private List<FavouritePlace> getAllCategoriesPlaces(long chatId) {
        List<FavouritePlace> allPlaces = new ArrayList<>();

        allPlaces.addAll(getPlaces(chatId, FoodHandler.CATEGORY_FOOD));
        allPlaces.addAll(getPlaces(chatId, CultureHandler.CATEGORY_CULTURE));
        allPlaces.addAll(getPlaces(chatId, AttractionsHandler.CATEGORY_ATTRACTIONS));

        return allPlaces;
    }

    /**
     * Возврат списка мест по городу и категории
     *
     * @param chatId   - идентификатор пользователя
     * @param city     - город
     * @param category - категория
     */
    private List<FavouritePlace> getPlacesForCityAndCategory(long chatId, String city, String category) {
        List<FavouritePlace> places = getPlaces(chatId, category);

        if (places.isEmpty()) {
            return List.of();
        }

        List<FavouritePlace> thisCityPlaces = new ArrayList<>();

        for (FavouritePlace place : places) {
            if (place.getCity().equals(city)) {
                thisCityPlaces.add(place);
            }
        }

        return thisCityPlaces;
    }

    /**
     * Добавление места в избранное
     *
     * @param chatId   - идентификатор пользователя
     * @param city     - название города
     * @param category - название категории
     * @param place    - место, которое добавляем в избранное
     * @return - true, если место добавлено, иначе false
     */
    public boolean addPlace(long chatId, String city, String category, Place place) throws SQLException {
        return storage.addFavourite(chatId, city, category, place);
    }

    /**
     * Удаления места из избранного пользователя по идентификатору места избранного
     *
     * @param chatId      - идентификатор избранного
     * @param favouriteId - идентификатор избранного места в бд
     * @return - true место удалено, иначе false
     * @throws SQLException - пробрасывание ошибки от бд
     */
    public boolean deletePlace(long chatId, long favouriteId) throws SQLException {
        return storage.deleteFavourite(chatId, favouriteId);
    }

    /**
     * Проверка есть ли у пользователя избранное вообще
     * Нужно при вызове: /favourites, [избранное]
     *
     * @param chatId - идентификатор пользователя
     * @return - true, если есть, иначе false
     */
    public boolean hasPlaces(long chatId) {
        return !getAllCategoriesPlaces(chatId).isEmpty();
    }

    /**
     * Проверка есть ли у пользователя избранное по городу
     * Нужно если при просьбе: Напишите название города в избранном
     * пользователь укажет город, которого нет в избранном
     *
     * @param chatId - идентификатор пользователя
     * @param city   - город
     * @return - true, если есть, иначе false
     */
    public boolean hasForCityFavourites(long chatId, String city) {
        List<FavouritePlace> places = getAllCategoriesPlaces(chatId);

        for (FavouritePlace place : places) {
            if (place.getCity().equals(city)) {
                return true;
            }
        }

        return false;
    }

    /**
     * Проверка есть ли у пользователя избранное по категории для конкретного города
     * Нужно для вопроса: В какое избранное хотите перейти: еда, развлечения?
     *
     * @param chatId   - идентификатор пользователя
     * @param city     - город
     * @param category - категория
     * @return - true, если есть, иначе false
     */
    public boolean hasCategoryPlacesInCity(long chatId, String city, String category) {
        return !getPlacesForCityAndCategory(chatId, city, category).isEmpty();
    }

    /**
     * Поиск места из избранного пользователя
     *
     * @param chatId   - идентификатор пользователя
     * @param city     - текущий город в избранном
     * @param category - текущая категория в избранном
     * @param number   - номер места
     * @return - возврат места или null, если места нет в списке
     */
    public FavouritePlace findUserFavouritePlace(long chatId, String city, String category, int number) {
        List<FavouritePlace> places = getPlacesForCityAndCategory(chatId, city, category);

        if (number < 1 || number > places.size()) {
            return null;
        }

        return places.get(number - 1);
    }

    /**
     * Возврат избранного пользователя, например:
     * 1. ⭐ Екатеринбург: 🥗 0 · 🕌 0 · 🎡 1
     * 2. ⭐ Ижевск: 🥗 2 · 🕌 0 · 🎡 0
     * 3. ⭐ Москва: 🥗 1 · 🕌 0 · 🎡 1
     */
    public String getFavourites(long chatId) {
        Map<String, FavouritesTitle> favourites = new HashMap<>();
        List<FavouritePlace> places = getAllCategoriesPlaces(chatId);
        List<String> answer = new ArrayList<>();

        for (FavouritePlace place : places) {
            favourites.computeIfAbsent(place.getCity(), newPlace -> new FavouritesTitle(place.getCity()))
                    .incrementCategoryPlaces(place.getCategory());
        }

        int number = 0;
        for (FavouritesTitle title : favourites.values()) {
            number++;
            answer.add(number + ". " + title.format());
        }

        return String.join("\n\n", answer);
    }

    /**
     * Возврат избранного в связке город + категория, например:
     * 🥗 Еда · Ижевск
     * 1.📍 Дом хлеба, Октябрьский переулок
     * 2.📍 Дом хлеба, Оранжерейный тракт
     * или пустой строки, если по выбранной категории нет избранного
     *
     * @param chatId   - идентификатор пользователя
     * @param city     - город
     * @param category - категория
     */
    public String getFormatPlacesForCityAndCategory(long chatId, String city, String category) {
        List<FavouritePlace> places = getPlacesForCityAndCategory(chatId, city, category);

        if (places.isEmpty()) {
            return "";
        }

        List<String> thisCityPlaces = new ArrayList<>();
        thisCityPlaces.add(titleFavouritesFormat(city, category));
        int num = 1;

        for (FavouritePlace place : places) {
            thisCityPlaces.add(num + "." + place.format());
            num++;
        }

        return String.join("\n\n", thisCityPlaces);
    }

    /**
     * Форматирование заголовка для финального вывода мест в избранном
     * Пример: 🥗 Еда · Екатеринбург
     */
    private String titleFavouritesFormat(String city, String category) {
        String emj, rusNameCategory;

        switch (category) {
            case "food" -> {
                emj = "🥗";
                rusNameCategory = "Еда";
            }

            case "culture" -> {
                emj = "🕌";
                rusNameCategory = "Культура";
            }

            case "attractions" -> {
                emj = "🎡";
                rusNameCategory = "Развлечения";
            }

            default -> {
                emj = "";
                rusNameCategory = "";
            }
        }

        return String.format("%s  %s · %s", emj, rusNameCategory, city);
    }
}
