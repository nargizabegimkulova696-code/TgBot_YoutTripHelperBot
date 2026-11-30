package org.example.handler.command.favourites;

import org.example.handler.ButtonHandler;
import org.example.response.DialogResponse;
import org.example.response.KeyboardFactory;
import org.example.session.BotSession;
import org.example.session.DialogState;

/**
 * Обработчик кнопки [удалить] в избранном
 */
public class DeleteFavouritesHandler implements ButtonHandler {
    /**
     * Чтобы удалить место из избранного, нужно находиться в нем
     */
    private final static String WRONG_INTERACTION = "Чтобы удалить место из избранного, " +
            "нужно выбрать город и категорию";
    /**
     * Если пользователь находится в избранном
     */
    private final static String DELETE_NUMBER = "Напишите номер места, которое хотите удалить";

    /**
     * Клавиатура кнопок
     */
    private final KeyboardFactory keyboard = new KeyboardFactory();

    @Override
    public DialogResponse execute(BotSession session) {
        if (session.getFavouriteCity() == null || session.getFavouriteCategory() == null) {
            return new DialogResponse(WRONG_INTERACTION);
        }

        session.setState(DialogState.DELETE_IN_FAVOURITES);
        return new DialogResponse(DELETE_NUMBER, keyboard.build(session.getState()));
    }
}
