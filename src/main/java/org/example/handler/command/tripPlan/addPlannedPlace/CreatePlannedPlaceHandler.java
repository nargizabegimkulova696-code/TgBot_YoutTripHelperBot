package org.example.handler.command.tripPlan.addPlannedPlace;

import org.example.handler.ButtonHandler;
import org.example.response.DialogResponse;
import org.example.response.KeyboardFactory;
import org.example.session.BotSession;
import org.example.session.DialogState;

/**
 * Обработчик нажатия кнопки [ввести название и адрес]
 */
public class CreatePlannedPlaceHandler implements ButtonHandler {
    /**
     * Ответное сообщение пользователю при нажатии кнопки
     */
    private final static String ANSWER = "✏️ Напишите название места, в которое " +
            "хотите отправиться в формате: Название, Адрес";

    /**
     * Соответствующая клавиатура кнопок
     */
    private final KeyboardFactory keyboard = new KeyboardFactory();

    @Override
    public DialogResponse execute(BotSession session) {
        session.setState(DialogState.ADD_OWN_PLANNED_PLACE);
        return new DialogResponse(ANSWER, keyboard.backBuild());
    }
}
