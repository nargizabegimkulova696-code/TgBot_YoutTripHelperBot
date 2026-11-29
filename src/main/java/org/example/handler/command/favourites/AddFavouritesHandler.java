package org.example.handler.command.favourites;

import org.example.handler.ButtonHandler;
import org.example.response.DialogResponse;
import org.example.response.KeyboardFactory;
import org.example.server.ServiceState;
import org.example.session.BotSession;
import org.example.session.DialogState;

/**
 * Обработчик кнопки [добавить в избранное]
 */
public class AddFavouritesHandler implements ButtonHandler {
    /**
     * Добавление места доступно в теге
     * одной из категорий: еда, культура, развлечения
     */
    private final static String NO_TAG = "Чтобы добавить место в избранное, нужно перейти в одну " +
            "из категорий: еда, культура, развлечения";

    /**
     * Пользователь находится в теге
     */
    private final static String ADD_PLACE = "Напишите номер места, которое хотите добавить";

    /**
     * Сервис делает проверку на пребывании в состоянии тега
     */
    private final ServiceState service = new ServiceState();

    /**
     * Клавиатура кнопок
     */
    private final KeyboardFactory keyboard = new KeyboardFactory();

    @Override
    public DialogResponse execute(BotSession session) {
        if (!service.onStateTagPlaces(session)) {
            return new DialogResponse(NO_TAG, keyboard.build(session.getState()));
        }

        session.setState(DialogState.ADD_IN_FAVOURITES);
        return new DialogResponse(ADD_PLACE, keyboard.build(session.getState()));
    }
}
