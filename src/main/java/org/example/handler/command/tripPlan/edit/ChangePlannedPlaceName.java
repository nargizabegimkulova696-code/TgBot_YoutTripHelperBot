package org.example.handler.command.tripPlan.edit;

import org.example.handler.ButtonHandler;
import org.example.response.DialogResponse;
import org.example.response.KeyboardFactory;
import org.example.session.BotSession;
import org.example.session.DialogState;

/**
 * Обработчик кнопки [название].
 * Пользователь меняет название места на путешествие в плане
 */
public class ChangePlannedPlaceName implements ButtonHandler {
    /**
     * Пользователь должен ввести новое название места
     */
    private static final String CHANGE_NAME = "✏️ Напишите новое название места";

    /**
     * Клавиатура кнопок
     */
    private static final KeyboardFactory keyboard = new KeyboardFactory();

    @Override
    public DialogResponse execute(BotSession session) {
        session.setState(DialogState.CHANGE_PLANNED_PLACE_NAME);
        return new DialogResponse(CHANGE_NAME, keyboard.backBuild());
    }
}
