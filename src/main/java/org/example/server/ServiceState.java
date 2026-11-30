package org.example.server;

import org.example.session.BotSession;
import org.example.session.DialogState;

/**
 * Класс по работе с состояниями пользователя
 */
public class ServiceState {
    /**
     * Меняет состояние сессии на то, которое написано у него в категории
     * т.е. если category = food, то state = CATEGORY_FOOD
     *
     * @param session - сессия одного пользователя
     */
    public void changeOnCategoryState(BotSession session) {
        switch (session.getCategory()) {
            case "food" -> {
                session.setState(DialogState.CATEGORY_FOOD);
            }
            case "culture" -> {
                session.setState(DialogState.CATEGORY_CULTURE);
            }
            default -> {
                session.setState(DialogState.CATEGORY_ATTRACTIONS);
            }
        }
    }

    /**
     * Чтобы добавить место в избранное, нужно находиться в состоянии тега
     * одной из категорий: еда, культура, развлечения
     *
     * @param session - сессия пользователя
     */
    public boolean onStateTagPlaces(BotSession session) {
        switch (session.getState()) {
            case IN_TAG_FOOD, IN_TAG_CULTURE, IN_TAG_ATTRACTIONS -> {
                return true;
            }
            default -> {
                return false;
            }
        }
    }
}
