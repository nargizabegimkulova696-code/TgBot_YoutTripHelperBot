package org.example.handler.command.tripPlan;

import org.example.handler.ButtonHandler;
import org.example.response.DialogResponse;
import org.example.response.KeyboardFactory;
import org.example.session.BotSession;
import org.example.session.DialogState;

/**
 * Обработчик кнопки [составить план]
 */
public class CreateTripPlanHandler implements ButtonHandler {
    /**
     * Сообщение, которое получить пользователь
     */
    private static final String ASK_CITY = "🌇 Напишите название города, " +
            "в который планируете отправиться ✈️";

    /**
     * Клавиатура кнопок
     */
    private final KeyboardFactory keyboard = new KeyboardFactory();

    @Override
    public DialogResponse execute(BotSession session) {
        session.setState(DialogState.WAITING_FOR_TRIP_PLAN_CITY);
        return new DialogResponse(ASK_CITY, keyboard.backBuild());
    }
}
