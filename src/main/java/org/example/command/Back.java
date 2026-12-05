package org.example.command;

import org.example.response.DialogResponse;
import org.example.response.GuideText;
import org.example.response.KeyboardFactory;
import org.example.server.ServiceState;
import org.example.session.BotSession;
import org.example.session.DialogState;

/**
 * Класс, метод которого создает ответное сообщение при нажатии кнопки back
 */
public class Back {
    /**
     * Меняет состояние сессии на состояние категории, в которой находится пользователь
     * т.е. возврат от состояний ADD_PLACE, EDIT_PLACE, DELETE_PLACE к категории
     */
    private final ServiceState serviceState = new ServiceState();
    /**
     * Тексты для взаимодействия бота с пользователем
     */
    private final GuideText guideText = new GuideText();


    /**
     * Метод создает ответное сообщение пользователю при нажатии кнопки back
     * @param session - по сессии пользователя определяется в какое состояние его нужно вернуть
     * @return DialogResponse ответное сообщение, которое получает пользователь, при возврате на итерацию выше
     */
    public DialogResponse back(BotSession session) {
        KeyboardFactory keyboard = new KeyboardFactory();

        switch (session.getState()) {
            case WAITING_FOR_CITY, CITY_SELECTED -> {
                session.requestCity();
                return new DialogResponse(guideText.welcome());
            }
            case IN_TAG_FOOD -> session.setState(DialogState.CATEGORY_FOOD);
            case IN_TAG_CULTURE -> session.setState(DialogState.CATEGORY_CULTURE);
            case IN_TAG_ATTRACTIONS -> session.setState(DialogState.CATEGORY_ATTRACTIONS);

            case ADD_IN_FAVOURITES, ADD_PLACE, EDIT_PLACE, DELETE_PLACE -> serviceState.changeOnCategoryState(session);

            default -> {
                if (session.getCity() == null) {
                    session.requestCity();
                    return new DialogResponse(guideText.welcome());
                }

                session.setState(DialogState.CITY_SELECTED);
                return new DialogResponse(guideText.cityMenu(session.getCity()), keyboard.build(session.getState()));
            }
        }

        return new DialogResponse(
                guideText.tags(session.getCity(), session.getState()),
                keyboard.build(session.getState()));
    }
}
