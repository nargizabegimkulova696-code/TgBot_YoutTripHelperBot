package org.example.handler.states.tripPlan.edit;

import org.example.handler.StateHandler;
import org.example.paging.tripPlan.DayCallback;
import org.example.response.DialogResponse;
import org.example.response.KeyboardFactory;
import org.example.session.BotSession;
import org.example.session.DialogState;
import org.example.storage.plans.PlannedPlace;

/**
 * Обработчик нажатия кнопки редактирования места в плане на день
 */
public class EditPlannedPlaceButtonHandler implements StateHandler {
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
     * Сообщение с просьбой ввести номер места для изменения
     */
    private final static String ANSWER = "Введите номер места, которое хотите изменить";

    /**
     * Клавиатуры для ответов бота
     */
    private final KeyboardFactory keyboard = new KeyboardFactory();

    @Override
    public DialogResponse handle(String text, BotSession session) {
        String[] parts = text.split("\\|");

        if (parts.length != CALLBACK_PARTS) {
            return new DialogResponse(CALLBACK_ERROR, keyboard.backBuild());
        }

        try {
            DayCallback callback = new DayCallback(parts[1]);

            session.setState(DialogState.EDIT_PLANNED_PLACE);
            session.setPlannedPlace(new PlannedPlace(callback.getDate()));

            return new DialogResponse(ANSWER, keyboard.backBuild());
        } catch (IllegalArgumentException e) {
            return new DialogResponse(e.getMessage(), keyboard.backBuild());
        }
    }
}
