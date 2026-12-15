package org.example.handler.states.tripPlan.edit;

import org.example.handler.StateHandler;
import org.example.response.DialogResponse;
import org.example.response.KeyboardFactory;
import org.example.server.TripPlanService;
import org.example.session.BotSession;
import org.example.session.DialogState;
import org.example.storage.plans.PlannedPlace;

import java.sql.SQLException;
import java.time.LocalDate;

/**
 * Обработчик состояния выбора места для редактирования в плане путешествия
 */
public class EditPlannedPlaceStateHandler implements StateHandler {
    /**
     * Сервис для поиска мест в плане путешествия
     */
    private final TripPlanService tripPlanService;

    /**
     * Сообщение, если введённый текст не является числом
     */
    private final static String NOT_A_NUMBER = "✖️ Неверный формат ввода. Введите номер места";

    /**
     * Сообщение об ошибке базы данных при поиске места
     */
    private final static String CONNECTION_ERROR = "Не удалось найти место, повторите попытку позже";

    /**
     * Сообщение, если места с введённым номером нет в плане на день
     */
    private final static String NUMBER_LIMIT_ERROR = "Введите номер места, " +
            "который соответствует номерам из плана на день";

    /**
     * Шаблон сообщения с выбранным местом и вопросом, что изменить
     */
    private final static String SELECT = "%s\nЧто изменить название или адрес места?";

    /**
     * Клавиатура для ответов бота
     */
    private final KeyboardFactory keyboard = new KeyboardFactory();

    /**
     * Создаёт обработчик выбора места для редактирования.
     *
     * @param tripPlanService сервис для поиска мест в плане путешествия
     */
    public EditPlannedPlaceStateHandler(TripPlanService tripPlanService) {
        this.tripPlanService = tripPlanService;
    }

    @Override
    public DialogResponse handle(String text, BotSession session) {
        try {
            int number = Integer.parseInt(text);

            try {
                long chatId = session.getChatId();
                long planId = session.getTripPlan().getId();
                LocalDate date = session.getPlannedPlace().getDate();

                PlannedPlace place = tripPlanService.findPlannedPlace(chatId, planId, date, number);

                if (place == null) {
                    return new DialogResponse(NUMBER_LIMIT_ERROR, keyboard.backBuild());
                }

                session.setPlannedPlace(place);

                return new DialogResponse(String.format(SELECT, place.format()),
                        keyboard.selectToEditPlannedPlace());
            } catch (SQLException e) {
                session.setState(DialogState.CONNECTION_TRIP_PLAN_ERROR);
                return new DialogResponse(CONNECTION_ERROR, keyboard.backBuild());
            }

        } catch (NumberFormatException e) {
            session.setState(DialogState.CONNECTION_TRIP_PLAN_ERROR);
            return new DialogResponse(NOT_A_NUMBER, keyboard.backBuild());
        }
    }
}
