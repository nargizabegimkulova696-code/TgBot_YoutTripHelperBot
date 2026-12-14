package org.example.handler.states.tripPlan;

import org.example.handler.StateHandler;
import org.example.paging.tripPlan.DayCallback;
import org.example.response.DialogResponse;
import org.example.response.KeyboardFactory;
import org.example.session.BotSession;
import org.example.session.DialogState;
import org.example.storage.plans.PlannedPlace;

/**
 * Обработчик выбора дня, на который пользователь хочет составить план
 */
public class ChooseDayHandler implements StateHandler {
    /**
     * Пользователь выбрал день, далее выбор категории
     */
    private final static String ANSWER = "Выберите пункт, который хотите заполнить 👇";

    /**
     * Клавиатура кнопок
     */
    private final KeyboardFactory keyboard = new KeyboardFactory();

    @Override
    public DialogResponse handle(String text, BotSession session) {
        try {
            DayCallback callback = new DayCallback(text);

            session.setState(DialogState.SELECT_CATEGORY_FOR_PLACES);
            session.setPlannedPlace(new PlannedPlace(callback.getDate()));

            return new DialogResponse(ANSWER, keyboard.selectCategoryByPlacesBuilder());
        } catch (IllegalArgumentException e) {
            return new DialogResponse(e.getMessage(), keyboard.backBuild());
        }
    }
}
