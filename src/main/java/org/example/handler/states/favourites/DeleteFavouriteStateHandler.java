package org.example.handler.states.favourites;

import org.apache.commons.lang3.StringUtils;
import org.example.handler.StateHandler;
import org.example.response.DialogResponse;
import org.example.response.KeyboardFactory;
import org.example.server.FavouritesService;
import org.example.session.BotSession;
import org.example.session.DialogState;
import org.example.storage.favourites.FavouritePlace;

import java.sql.SQLException;

/**
 * Обработчик состояния удаления места
 */
public class DeleteFavouriteStateHandler implements StateHandler {
    /**
     * Сервис для удаления места из избранного
     */
    private final FavouritesService service;

    /**
     * Пользователь отправил вместо номера места ччто-то другое
     */
    private final static String WRONG_INTERACTION = "Чтобы удалить место, нужно ввести его номер";

    /**
     * Пользователь ввел номер места, которого нет в избранном
     */
    private final static String WRONG_NUMBER = "В избранном нет места с таким номером";

    /**
     * Не удалось удалить избранного из-за ошибки от бд
     */
    private final static String CONNECTION_ERROR = "Ошибка подключения, повторите попытку позже";

    /**
     * Если пользователь удалил последнее место в избранном
     */
    private final static String NO_FAVOURITES_ANYMORE = "По данной категории больше нет избранного";

    /**
     * При удалении места ошибки от бд не было, но результат удаления был false
     */
    private final static String DELETE_ERROR = "Не удалось удалить место";

    /**
     * Место удалено
     */
    private final static String DELETE = "Место успешно удалено из избранного\n\n";

    /**
     * Клавиатура кнопок
     */
    private final KeyboardFactory keyboard = new KeyboardFactory();

    /**
     * Создания сервиса
     *
     * @param service - сервис избранного
     */
    public DeleteFavouriteStateHandler(FavouritesService service) {
        this.service = service;
    }

    @Override
    public DialogResponse handle(String text, BotSession session) {
        try {
            int number = Integer.parseInt(text);

            FavouritePlace place = service.findUserFavouritePlace(session.getChatId(),
                    session.getFavouriteCity(), session.getFavouriteCategory(), number);

            if (place == null) {
                return new DialogResponse(WRONG_NUMBER, keyboard.build(session.getState()));
            }

            try {
                if (service.deletePlace(session.getChatId(), place.getId())) {
                    session.setState(DialogState.FAVOURITES);

                    String answer = service.getFormatPlacesForCityAndCategory(session.getChatId(),
                            session.getFavouriteCity(), session.getFavouriteCategory());

                    session.setFavouriteCity(null);
                    session.setFavouriteCategory(null);

                    if (StringUtils.isBlank(answer)) {
                        return new DialogResponse(NO_FAVOURITES_ANYMORE, keyboard.build(session.getState()));
                    }

                    return new DialogResponse(DELETE + answer, keyboard.favouriteForReadBuild());
                }

                return new DialogResponse(DELETE_ERROR, keyboard.build(session.getState()));
            } catch (SQLException e) {
                return new DialogResponse(CONNECTION_ERROR, keyboard.build(session.getState()));
            }

        } catch (NumberFormatException e) {
            return new DialogResponse(WRONG_INTERACTION, keyboard.build(session.getState()));
        }
    }
}
