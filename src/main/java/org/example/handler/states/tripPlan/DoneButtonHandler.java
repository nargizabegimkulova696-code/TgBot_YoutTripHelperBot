package org.example.handler.states.tripPlan;

import org.example.handler.StateHandler;
import org.example.handler.command.tripPlan.CompleteTripPlanHandler;
import org.example.paging.tripPlan.DayCallback;
import org.example.response.DialogResponse;
import org.example.response.KeyboardFactory;
import org.example.server.TripPlanService;
import org.example.session.BotSession;
import org.example.session.DialogState;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Обработчик кнопки [готово]
 */
public class DoneButtonHandler implements StateHandler {
    /**
     * Сервис для взаимодействия с бд планов пользователей
     */
    private final TripPlanService service;

    /**
     * Callback кнопки [готово] - "com:done|" + date.
     * При split("\\|") массив строк должен состоять из двух частей callback
     */
    private static final int PARTS_LENGTH = 2;

    /**
     * При разборе callback кнопки произошла ошибка
     */
    private static final String PARTS_ERROR = "Повторите попытку позже";

    /**
     * При запросе плана на день или итогового произошла ошибка от бд
     */
    private static final String SQL_ERROR = "Ошибка при составлении плана, повторите попытку позднее";

    /**
     * Ответ при нажатии кнопки [готово], если в плане остались незаполненные дни
     */
    private static final String DAY_PLAN = "📌 Итоговый план на день: %s. \n\nВыберете следующий день 👇";

    /**
     * Клавиатура кнопок
     */
    private final KeyboardFactory keyboard = new KeyboardFactory();

    /**
     * Создает обработчик нажатия кнопки [готово]
     *
     * @param service - сервис для взаимодействия с бд пользователей
     */
    public DoneButtonHandler(TripPlanService service) {
        this.service = service;
    }

    @Override
    public DialogResponse handle(String text, BotSession session) {
        String[] callbackParts = text.split("\\|");

        if (callbackParts.length != PARTS_LENGTH) {
            session.setState(DialogState.CONNECTION_TRIP_PLAN_ERROR);
            return new DialogResponse(PARTS_ERROR, keyboard.backBuild());
        }

        LocalDate currentDay = new DayCallback(callbackParts[1]).getDate();
        LocalDate startDay = session.getTripPlan().getStartDate();
        LocalDate endDay = session.getTripPlan().getEndDate();

        try {
            int period = (int) ChronoUnit.DAYS.between(startDay, endDay) + 1;

            long chatId = session.getChatId();
            long planId = session.getTripPlan().getId();

            List<LocalDate> dates = service.allDayFilled(chatId, planId, startDay, period);

            if (dates.isEmpty()) {
                return new CompleteTripPlanHandler(service).execute(session);
            }

            session.setState(DialogState.CHOOSING_DAY);
            String answer = String.format(DAY_PLAN, service.getFormatDayPlan(chatId, planId, currentDay));
            return new DialogResponse(answer, keyboard.selectNextDayBuilder(dates));

        } catch (SQLException e) {
            session.setState(DialogState.CONNECTION_TRIP_PLAN_ERROR);
            return new DialogResponse(SQL_ERROR, keyboard.backBuild());
        }

    }
}
