package org.example.handler.states.tripPlan.selectHandlers;

import org.example.handler.StateHandler;
import org.example.handler.states.TagHandler;
import org.example.response.Button;
import org.example.response.DialogResponse;
import org.example.response.KeyboardFactory;
import org.example.session.BotSession;
import org.example.session.DialogState;

import java.util.List;

/**
 * Обработчик выбора места по тегу при составлении плана путешествия
 */
public class SelectPlaceFromTagHandler implements StateHandler {
    /**
     * Обработчик тегов, которому делегируется получение списка мест
     */
    private final TagHandler tagHandler;

    /**
     * Сообщение с просьбой выбрать категорию с помощью кнопок
     */
    private static final String CHOOSE_TAG = "Выберите, что вас интересует, с помощью кнопок.";

    /**
     * Клавиатуры для ответов бота
     */
    private final KeyboardFactory keyboard = new KeyboardFactory();

    /**
     * Создаёт обработчик выбора места по тегу.
     *
     * @param tagHandler обработчик тегов, которому делегируется обработка
     */
    public SelectPlaceFromTagHandler(TagHandler tagHandler) {
        this.tagHandler = tagHandler;
    }

    @Override
    public DialogResponse handle(String text, BotSession session) {

        switch (session.getPlannedPlace().getCategory()) {
            case "food" -> {
                session.setState(DialogState.IN_TAG_FOOD);
            }
            case "culture" -> {
                session.setState(DialogState.IN_TAG_CULTURE);
            }
            case "attractions" -> {
                session.setState(DialogState.IN_TAG_ATTRACTIONS);
            }
        }

        DialogResponse response = tagHandler.handle(text, session);
        session.setState(DialogState.SELECT_PLACE_FROM_TAG);

        if (response.getAnswer().equals(CHOOSE_TAG)) {
            return response;
        }

        List<Button> navigation = response.getListOfCommands().getFirst();

        return new DialogResponse(response.getAnswer(), keyboard.pageInTripPlanBuild(navigation));
    }
}
