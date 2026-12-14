package org.example.handler.command.tripPlan.edit;

import org.example.handler.ButtonHandler;
import org.example.response.DialogResponse;
import org.example.response.KeyboardFactory;
import org.example.session.BotSession;
import org.example.session.DialogState;

/**
 * Обработчик кнопки [адрес].
 * Пользователь меняет адрес места на путешествие в плане
 */
public class ChangePlannedPlaceAddress implements ButtonHandler {
    /**
     * Пользователь должен ввести новый адрес места
     */
    private static final String CHANGE_ADDRESS = "✏️ Введите новый адрес места";

    /**
     * Клавиатура кнопок
     */
    private static final KeyboardFactory keyboard = new KeyboardFactory();

    @Override
    public DialogResponse execute(BotSession session) {
        session.setState(DialogState.CHANGE_PLANNED_PLACE_ADDRESS);
        return new DialogResponse(CHANGE_ADDRESS, keyboard.backBuild());
    }
}
