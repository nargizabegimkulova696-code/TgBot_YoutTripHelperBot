package org.example.handler.command.tripPlan.addPlannedPlace.SelectPlace;

import org.example.handler.ButtonHandler;
import org.example.response.Button;
import org.example.response.DialogResponse;
import org.example.response.KeyboardFactory;
import org.example.session.BotSession;
import org.example.session.DialogState;

import java.util.List;

/**
 * Обработчик нажатия кнопки [выбрать из списка мест]
 */
public class SelectPlannedPlaceHandler implements ButtonHandler {
    /**
     * Вопрос к клавиатуре кнопок, состоящей из тегов,
     * относящихся к выбранной категории
     */
    private final static String QSN = "Что вас интересует?";

    /**
     * Категория не выбрана
     */
    private final static String CATEGORY_NOT_FOUND = "🔍 Категория не найдена, повторите попытку позже";

    /**
     * Клавиатура кнопок
     */
    private final KeyboardFactory keyboard = new KeyboardFactory();

    @Override
    public DialogResponse execute(BotSession session) {
        //при переходе к просмотру мест пользователь видит места по городу,
        // для которого он составляет план
        session.setCity(session.getTripPlan().getCity());

        String answer;
        String category = session.getPlannedPlace().getCategory();

        switch (category) {
            case "food" -> {
                session.setState(DialogState.CATEGORY_FOOD);
                answer = "🥞 ";
            }
            case "culture" -> {
                session.setState(DialogState.CATEGORY_CULTURE);
                answer = "🕌 ";
            }
            case "attractions" -> {
                session.setState(DialogState.CATEGORY_ATTRACTIONS);
                answer = "🎡 ";
            }
            default -> {
                return new DialogResponse(CATEGORY_NOT_FOUND, keyboard.backBuild());
            }
        }

        List<List<Button>> buttons = keyboard.build(session.getState());
        session.setState(DialogState.SELECT_PLACE_FROM_TAG);

        return new DialogResponse(answer + QSN, buttons);
    }
}
