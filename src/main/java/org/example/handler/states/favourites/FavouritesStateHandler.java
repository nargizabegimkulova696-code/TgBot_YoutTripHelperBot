package org.example.handler.states.favourites;

import org.apache.commons.lang3.StringUtils;
import org.example.handler.StateHandler;
import org.example.handler.command.categoryByPlaces.AttractionsHandler;
import org.example.handler.command.categoryByPlaces.CultureHandler;
import org.example.handler.command.categoryByPlaces.FoodHandler;
import org.example.response.DialogResponse;
import org.example.response.KeyboardFactory;
import org.example.server.CityServer;
import org.example.server.FavouritesService;
import org.example.session.BotSession;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Обработчик состояния избранного
 */
public class FavouritesStateHandler implements StateHandler {
    /**
     * Сервис для работы с городами из избранного
     */
    private final CityServer cityServer;

    /**
     * Сервис для: запросов к бд избранного и форматирования ответа
     */
    private final FavouritesService favouritesService;

    /**
     * По запрашиваемому городу есть избранное
     */
    private final static String CHOOSE_CATEGORY = "В какое избранное хотите перейти?";

    /**
     * Пользователь ввел название города, которого нет в избранном
     */
    private final static String WRONG_CITY = "Вводите название городов из избранного";

    /**
     * Пользователь отправляет некорректные сообщения.
     * В избранном корректные сообщения: название города или категории для просмотра избранного
     */
    private final static String WRONG_INTERACTION = "Чтобы воспользоваться избранным вводите те значения, " +
            "которые просит бот";

    /**
     * CallBack кнопки категории еда в избранном,
     * когда пользователь выбирает в какую категорию перейти
     */
    private final static String CALLBACK_BUTTON_FOOD = "fav:cat:food";

    /**
     * CallBack кнопки категории культура в избранном,
     * когда пользователь выбирает в какую категорию перейти
     */
    private final static String CALLBACK_BUTTON_CULTURE = "fav:cat:culture";

    /**
     * CallBack кнопки категории развлечения в избранном,
     * когда пользователь выбирает в какую категорию перейти
     */
    private final static String CALLBACK_BUTTON_ATTRACTIONS = "fav:cat:attractions";

    /**
     * Клавиатура кнопок
     */
    private final KeyboardFactory keyboard = new KeyboardFactory();

    /**
     * Создание сервисов
     *
     * @param cityServer        - сервис для обработки названия города
     * @param favouritesService - сервис для избранного
     */
    public FavouritesStateHandler(CityServer cityServer, FavouritesService favouritesService) {
        this.cityServer = cityServer;
        this.favouritesService = favouritesService;
    }

    @Override
    public DialogResponse handle(String text, BotSession session) {
        try {
            if (StringUtils.isNotBlank(cityServer.findCityByName(text))) {
                String city = cityServer.findCityByName(text);

                if (!favouritesService.hasForCityFavourites(session.getChatId(), city)) {
                    return new DialogResponse(WRONG_CITY, keyboard.build(session.getState()));
                }

                session.setFavouriteCity(city);
                List<String> categories = new ArrayList<>();

                if (favouritesService.hasCategoryPlacesInCity(session.getChatId(), city, FoodHandler.CATEGORY_FOOD)) {
                    categories.add(String.format("🥗 Еда|%s", CALLBACK_BUTTON_FOOD));
                }

                if (favouritesService.hasCategoryPlacesInCity(session.getChatId(), city, CultureHandler.CATEGORY_CULTURE)) {
                    categories.add(String.format("🕌 Культура|%s", CALLBACK_BUTTON_CULTURE));
                }

                if (favouritesService.hasCategoryPlacesInCity(session.getChatId(), city,
                        AttractionsHandler.CATEGORY_ATTRACTIONS)) {
                    categories.add(String.format("🎡 Развлечения|%s", CALLBACK_BUTTON_ATTRACTIONS));
                }

                return new DialogResponse(CHOOSE_CATEGORY,
                        keyboard.chooseCategoryInFavouritesBuild(categories));
            }
        } catch (IOException e) {
            //игнорируем намеренно, так как обрабатывается этим методом не только названия города
        }

        switch (text) {
            case CALLBACK_BUTTON_FOOD -> {
                return makeResponseForFavourites(session, FoodHandler.CATEGORY_FOOD);
            }
            case CALLBACK_BUTTON_CULTURE -> {
                return makeResponseForFavourites(session, CultureHandler.CATEGORY_CULTURE);
            }
            case CALLBACK_BUTTON_ATTRACTIONS -> {
                return makeResponseForFavourites(session, AttractionsHandler.CATEGORY_ATTRACTIONS);
            }
        }

        return new DialogResponse(WRONG_INTERACTION, keyboard.build(session.getState()));
    }

    /**
     * Возврат избранного, например:
     * 🎡 Развлечения · Москва
     * 1.📍 Звёздочка, Таганская улица, 1/2
     * или сообщения о том, что избранного по данной категории нет
     *
     * @param session  - сессия пользователя
     * @param category - категория избранного по городу
     */
    private DialogResponse makeResponseForFavourites(BotSession session, String category) {
        session.setFavouriteCategory(category);

        String answer = favouritesService.getFormatPlacesForCityAndCategory(session.getChatId(),
                session.getFavouriteCity(), category);

        return new DialogResponse(answer, keyboard.favouriteForReadBuild());
    }
}
