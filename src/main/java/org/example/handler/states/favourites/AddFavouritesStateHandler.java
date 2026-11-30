package org.example.handler.states.favourites;

import org.example.command.places.Place;
import org.example.handler.StateHandler;
import org.example.response.DialogResponse;
import org.example.response.KeyboardFactory;
import org.example.server.FavouritesService;
import org.example.server.TripServer;
import org.example.session.BotSession;
import org.example.session.DialogState;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Обработчик состояния добавления места в избранное
 */
public class AddFavouritesStateHandler implements StateHandler {
    /**
     * Сервис для: запросов к бд избранного,
     * форматирования финального ответа
     */
    private final FavouritesService favouritesService;

    /**
     * Сервис для запросов к местам,
     * чтобы найти место, которое пользователь хочет добавить
     */
    private final TripServer tripService;

    /**
     * Пользователь вместо номера места написал что-то другое
     */
    private final static String NUMBER_ERROR = "Чтобы добавить место в избранное, " +
            "нужно написать его номер";

    /**
     * Номер места не входит в границы, предоставленного пользователю, списка мест
     */
    private final static String NUMBER_NOT_IN_LIST = "Чтобы добавить место в избранное, " +
            "укажите номер места из списка";

    /**
     * При запросе к бд или апи было выброшено исключение
     */
    private final static String CONNECTION_ERROR = "Ошибка подключения, повторите попытку позже";

    /**
     * Пользователь хочет добавить место в избранное, которое уже добавлено
     */
    private final static String HAS_PLACE_IN_FAVOURITES = "Место уже добавлено в избранное";

    /**
     * Место было успешно добавлено
     */
    private final static String PLACE_IS_ADDED = "Место успешно добавлено в избранное\n\n";

    /**
     * Клавиатура кнопок
     */
    private final KeyboardFactory keyboard = new KeyboardFactory();

    /**
     * Инициализация сервисов
     *
     * @param favouritesService - сервис для избранного
     * @param tripService       - сервис для поиска мест
     */
    public AddFavouritesStateHandler(FavouritesService favouritesService, TripServer tripService) {
        this.favouritesService = favouritesService;
        this.tripService = tripService;
    }

    @Override
    public DialogResponse handle(String text, BotSession session) {
        try {
            int num = Integer.parseInt(text);

            try {
                Place place = tripService.findPlace(session.getChatId(), session.getCity(), session.getTag(), num);

                if (place == null) {
                    return new DialogResponse(NUMBER_NOT_IN_LIST, keyboard.build(session.getState()));
                }

                try {
                    boolean booleanResAdd = favouritesService.addPlace(session.getChatId(),
                            session.getCity(), session.getCategory(), place);

                    if (!booleanResAdd) {
                        return new DialogResponse(HAS_PLACE_IN_FAVOURITES, keyboard.build(session.getState()));
                    }

                    String places = favouritesService.getFormatPlacesForCityAndCategory(session.getChatId(),
                            session.getCity(), session.getCategory());

                    session.setState(DialogState.FAVOURITES);
                    session.setFavouriteCity(session.getCity());
                    session.setFavouriteCategory(session.getCategory());
                    return new DialogResponse(PLACE_IS_ADDED + places, keyboard.favouriteForReadBuild());

                } catch (SQLException e) {
                    return new DialogResponse(CONNECTION_ERROR, keyboard.build(session.getState()));
                }
            } catch (IOException | SQLException e) {
                return new DialogResponse(CONNECTION_ERROR, keyboard.build(session.getState()));
            }

        } catch (NumberFormatException e) {
            return new DialogResponse(NUMBER_ERROR, keyboard.build(session.getState()));
        }
    }
}
