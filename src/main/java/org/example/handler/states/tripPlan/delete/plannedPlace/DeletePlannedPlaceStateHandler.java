package org.example.handler.states.tripPlan.delete.plannedPlace;

import org.example.handler.StateHandler;
import org.example.handler.states.tripPlan.view.PagingDayHandler;
import org.example.paging.tripPlan.DayCallback;
import org.example.response.DialogResponse;
import org.example.response.KeyboardFactory;
import org.example.server.TripPlanService;
import org.example.session.BotSession;
import org.example.session.DialogState;
import org.example.storage.plans.PlannedPlace;

import java.sql.SQLException;
import java.time.LocalDate;

/**
 * Обработчик состояния удаления места из плана путешествия
 */
public class DeletePlannedPlaceStateHandler implements StateHandler {
    /**
     * Сервис для поиска и удаления мест в плане путешествия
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
     * Сообщение об успешном удалении места
     */
    private final static String PLACE_IS_DELETE = "☑️ Место успешно удалено из плана\n\n";

    /**
     * Сообщение, если место не удалось удалить
     */
    private final static String PLACE_NOT_DELETE = "✖️ Не удалось удалить место из плана, " +
            "повторите попытку позднее\n\n";

    /**
     * Клавиатуры для ответов бота
     */
    private final KeyboardFactory keyboard = new KeyboardFactory();

    /**
     * Создаёт обработчик удаления места из плана.
     *
     * @param tripPlanService сервис для поиска и удаления мест в плане
     */
    public DeletePlannedPlaceStateHandler(TripPlanService tripPlanService) {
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

                session.setState(DialogState.VIEW_TRIP_PLAN);

                boolean delete = tripPlanService.deletePlannedPlace(chatId, planId, place.getId());

                DialogResponse response = new PagingDayHandler(tripPlanService)
                        .handle(new DayCallback(date).createCallback(), session);

                if (delete) {
                    return new DialogResponse(PLACE_IS_DELETE + response.getAnswer()
                            , response.getListOfCommands());
                }

                return new DialogResponse(PLACE_NOT_DELETE + response.getAnswer(),
                        response.getListOfCommands());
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
