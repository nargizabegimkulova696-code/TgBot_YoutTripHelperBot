package org.example.handler.command.tripPlan.addPlannedPlace.SelectPlace;

import org.example.handler.ButtonHandler;
import org.example.response.DialogResponse;
import org.example.response.KeyboardFactory;
import org.example.session.BotSession;
import org.example.session.DialogState;

/**
 * Обработчик кнопки [добавить в план].
 * Добавление места в план из списка мест,
 * при составлении плана на путешествие
 */
public class AddSelectPlannedPlaceHandler implements ButtonHandler {
    /**
     * Пользователю нужно выбрать номер места
     */
    private static final String ANSWER = "➕ Напишите номер места, которое хотите добавить в план";

    /**
     * Клавиатура кнопок
     */
    private final KeyboardFactory keyboard = new KeyboardFactory();

    @Override
    public DialogResponse execute(BotSession session) {
        session.setState(DialogState.ADD_SELECT_PLANNED_PLACE);
        return new DialogResponse(ANSWER, keyboard.backBuild());
    }
}
