package org.example.handler.states.tripPlan.delete.plannedPlace;

import org.example.handler.StateHandler;
import org.example.paging.tripPlan.DayCallback;
import org.example.response.DialogResponse;
import org.example.response.KeyboardFactory;
import org.example.session.BotSession;
import org.example.session.DialogState;
import org.example.storage.plans.PlannedPlace;

/**
 * Обработчик нажатия кнопки удаления места в плане на день
 */
public class DeletePlannedPlaceButtonHandler implements StateHandler {
    /**
     * Ожидаемое количество частей в данных кнопки (префикс и дата дня)
     */
    private final static int CALLBACK_PARTS = 2;

    /**
     * Сообщение об ошибке при неверных данных кнопки
     */
    private final static String CALLBACK_ERROR = "Ошибка при нажатии кнопки. " +
            "Повторите попытку позднее";

    /**
     * Сообщение с просьбой ввести номер места для удаления
     */
    private final static String ANSWER = "Введите номер места, которое хотите удалить";

    /**
     * Клавиатуры для ответов бота
     */
    private final KeyboardFactory keyboard = new KeyboardFactory();

    @Override
    public DialogResponse handle(String text, BotSession session) {
        String[] parts = text.split("\\|");

        if (parts.length != CALLBACK_PARTS) {
            session.setState(DialogState.CONNECTION_TRIP_PLAN_ERROR);
            return new DialogResponse(CALLBACK_ERROR, keyboard.backBuild());
        }

        try {
            DayCallback callback = new DayCallback(parts[1]);

            session.setState(DialogState.DELETE_PLANNED_PLACE);
            session.setPlannedPlace(new PlannedPlace(callback.getDate()));

            return new DialogResponse(ANSWER, keyboard.backBuild());
        } catch (IllegalArgumentException e) {
            session.setState(DialogState.CONNECTION_TRIP_PLAN_ERROR);
            return new DialogResponse(e.getMessage(), keyboard.backBuild());
        }
    }
}
