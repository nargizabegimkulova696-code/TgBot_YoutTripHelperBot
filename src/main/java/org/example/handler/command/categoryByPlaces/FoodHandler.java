package org.example.handler.command.categoryByPlaces;

import org.example.handler.ButtonHandler;
import org.example.response.DialogResponse;
import org.example.response.GuideText;
import org.example.response.KeyboardFactory;
import org.example.session.BotSession;
import org.example.session.DialogState;

/**
 * Обработчик категории food
 */
public class FoodHandler implements ButtonHandler {
    /**
     * Тексты для взаимодействия бота с пользователем
     */
    private final GuideText guideText = new GuideText();

    /**
     * Название категории, в которую перешел пользователь
     */
    public static final String CATEGORY_FOOD = "food";

    /**
     * Клавиатура кнопок
     */
    private final KeyboardFactory keyboard = new KeyboardFactory();

    @Override
    public DialogResponse execute(BotSession session) {
        if (session.getCity() == null) {
            return new DialogResponse(guideText.chooseCity());
        }

        session.setState(DialogState.CATEGORY_FOOD);
        session.setCategory(CATEGORY_FOOD);
        return new DialogResponse(
                guideText.tags(session.getCity(), session.getState()),
                keyboard.build(session.getState()));
    }
}
