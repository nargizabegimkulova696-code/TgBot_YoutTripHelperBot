package org.example.handler.states.tripPlan.selectHandlers;

import org.example.handler.StateHandler;
import org.example.handler.states.tripPlan.DoneButtonHandler;
import org.example.response.DialogResponse;
import org.example.response.KeyboardFactory;
import org.example.server.TripPlanService;
import org.example.session.BotSession;

/**
 * Обработчик выбора категории, по которой пользователь должен добавить следующее место в план
 */
public class CategoryForPlanHandler implements StateHandler {
    /**
     * Сервис для взаимодействия с бд планов пользователей
     */
    private final TripPlanService service;

    /**
     * Callback кнопки одной из категорий: category:food.
     * При split(":") в массиве строк должно быть две части callback
     */
    private final static int CALLBACK_PARTS = 2;

    /**
     * Пользователь, вместо нажатия кнопок, отправил текстовое сообщение
     */
    private static final String WRONG_INPUT = "👆 Чтобы перейти в следующий этап заполнения " +
            "плана выберете одну из кнопок выше";

    /**
     * Вопрос при выборе категории
     */
    private final static String ANSWER = "📨 Как хотите добавить место?";

    /**
     * Если пользователь заполнил уже несколько категорий на день в плане,
     * то в клавиатуре кнопок ему доступна кнопка "готово".
     */
    private final static String DONE_PREFIX = "com:done";

    /**
     * Клавиатура кнопок
     */
    private final KeyboardFactory keyboard = new KeyboardFactory();

    /**
     * Создает обработчика состояние выбора категории,
     * по которой будет добавлено место в план
     *
     * @param service - сервер для взаимодействия с бд планов пользователей
     */
    public CategoryForPlanHandler(TripPlanService service) {
        this.service = service;
    }

    @Override
    public DialogResponse handle(String text, BotSession session) {

        if (text.startsWith(DONE_PREFIX)) {
            return new DoneButtonHandler(service).handle(text, session);
        }

        String[] callbackParts = text.split(":");

        if (callbackParts.length != CALLBACK_PARTS) {
            return new DialogResponse(WRONG_INPUT, keyboard.backBuild());
        }

        String category = callbackParts[1];

        switch (category) {
            case "food", "culture", "attractions" -> {
                session.getPlannedPlace().setCategory(category);
            }
            default -> {
                return new DialogResponse(WRONG_INPUT, keyboard.backBuild());
            }
        }

        return new DialogResponse(ANSWER, keyboard.chooseHowAddPlaceBuilder());
    }
}
