package org.example.handler.command.tripPlan;

import org.example.handler.ButtonHandler;
import org.example.response.DialogResponse;
import org.example.response.KeyboardFactory;
import org.example.session.BotSession;
import org.example.session.DialogState;

/**
 * Обработчик кнопки удалить план
 */
public class DeleteTripPlanHandler implements ButtonHandler {
    /**
     * Пользователю нужно выбрать город,
     * план которого он хочет удалить
     */
    private static final String DELETE_ANSWER = "🖊️ Напишите название города, " +
            "план которого хотите удалить 🗑️";

    /**
     * Клавиатура кнопок
     */
    private final KeyboardFactory keyboard = new KeyboardFactory();

    @Override
    public DialogResponse execute(BotSession session) {
        session.setState(DialogState.DELETE_TRIP_PLAN);
        return new DialogResponse(DELETE_ANSWER, keyboard.backBuild());
    }
}
