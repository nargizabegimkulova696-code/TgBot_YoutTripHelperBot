package org.example.handler.command.favourites;

import org.example.handler.ButtonHandler;
import org.example.response.DialogResponse;
import org.example.response.KeyboardFactory;
import org.example.server.FavouritesService;
import org.example.session.BotSession;
import org.example.session.DialogState;

/**
 * Обработчик команды /favourites и кнопки [избранное]
 */
public class FavouritesHandler implements ButtonHandler {
    /**
     * Сервис избранного.
     * Нужен для: запросов к бд пользователя, форматирования ответов
     */
    private final FavouritesService service;

    /**
     * Создание сервиса
     */
    public FavouritesHandler(FavouritesService service) {
        this.service = service;
    }

    /**
     * У пользователя нет избранного, но выбран город
     */
    private final static String USER_HAS_CITY = "Чтобы добавить место в избранное, " +
            "нужно перейти в одну из категорий и выбрать тег";
    /**
     * У пользователя нет избранного и город не выбран
     */
    private final static String USER_NO_CITY = "Чтобы добавить место в избранное, сначала нужно выбрать город. " +
            "Для этого напишите его название";

    /**
     * У пользователя есть избранное
     */
    private final static String USER_HAS_FAVOURITES = "Напишите название города, " +
            "в избранное которого хотите перейти\n\n";

    /**
     * Клавиатура кнопок
     */
    private final KeyboardFactory keyboard = new KeyboardFactory();

    @Override
    public DialogResponse execute(BotSession session) {

        if (service.hasPlaces(session.getChatId())) {
            session.setState(DialogState.FAVOURITES);
            return new DialogResponse(USER_HAS_FAVOURITES + service.getFavourites(session.getChatId()),
                    keyboard.build(session.getState()));
        }

        if (session.getCity() != null) {
            session.setState(DialogState.FAVOURITES);
            return new DialogResponse(USER_HAS_CITY, keyboard.favouriteChooseCategoryBuild());
        }

        session.setState(DialogState.WAITING_FOR_CITY);
        return new DialogResponse(USER_NO_CITY);
    }
}
