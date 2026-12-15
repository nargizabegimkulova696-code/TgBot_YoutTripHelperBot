package org.example.handler.states.tripPlan.view;

import org.apache.commons.lang3.StringUtils;
import org.example.handler.StateHandler;
import org.example.handler.states.tripPlan.delete.plannedPlace.DeletePlannedPlaceButtonHandler;
import org.example.handler.states.tripPlan.edit.EditPlannedPlaceButtonHandler;
import org.example.paging.tripPlan.DayCallback;
import org.example.response.DialogResponse;
import org.example.response.KeyboardFactory;
import org.example.server.TripPlanService;
import org.example.session.BotSession;
import org.example.session.DialogState;

import java.sql.SQLException;
import java.time.LocalDate;

/**
 * Обработчик постраничного просмотра дней плана путешествия
 */
public class PagingDayHandler implements StateHandler {
    /**
     * Сервис для получения плана на день
     */
    private final TripPlanService tripPlanService;

    /**
     * Сообщение, если пользователь ввёл текст вместо нажатия на кнопку
     */
    private static final String WRONG_INTERACTION = "👆 Воспользуйтесь кнопками выше, чтобы продолжить";

    /**
     * Сообщение об ошибке базы данных при загрузке дня
     */
    private static final String SQL_ERROR = "Ошибка при загрузке дня, повторите попытку позже";

    /**
     * Текст, добавляемый к заголовку дня, если на этот день нет мест
     */
    private static final String NO_DAY_PLAN = "\n\nПлан на день отсутствует";

    /**
     * Шаблон заголовка дня
     */
    private static final String DAY = "📆 День %s";

    /**
     * Префикс данных кнопки удаления места
     */
    private static final String DELETE_PREFIX = "delete|";

    /**
     * Префикс данных кнопки редактирования места
     */
    private static final String EDIT_PREFIX = "edit|";

    /**
     * Клавиатуры для ответов бота
     */
    private final KeyboardFactory keyboard = new KeyboardFactory();

    /**
     * Создаёт обработчик просмотра дней плана.
     *
     * @param tripPlanService сервис для получения плана на день
     */
    public PagingDayHandler(TripPlanService tripPlanService) {
        this.tripPlanService = tripPlanService;
    }

    @Override
    public DialogResponse handle(String text, BotSession session) {
        if (text.startsWith(DELETE_PREFIX)) {
            return new DeletePlannedPlaceButtonHandler().handle(text, session);
        }

        if (text.startsWith(EDIT_PREFIX)) {
            return new EditPlannedPlaceButtonHandler().handle(text, session);
        }

        try {
            DayCallback currentDay = new DayCallback(text);
            try {
                LocalDate start = session.getTripPlan().getStartDate();
                LocalDate end = session.getTripPlan().getEndDate();

                String answer = String.format(DAY, currentDay.createData());
                String dayPlan = tripPlanService.getFormatDayPlan(session.getChatId(),
                        session.getTripPlan().getId(), currentDay.getDate());

                String result;
                boolean hasDayPlan;

                if (StringUtils.isNotBlank(dayPlan)) {
                    result = answer + dayPlan;
                    hasDayPlan = true;
                } else {
                    result = answer + NO_DAY_PLAN;
                    hasDayPlan = false;
                }

                return new DialogResponse(result,
                        keyboard.viewTripPlanDayBuild(currentDay.getDate(),
                                currentDay.hasNextDay(end), currentDay.hasPreviousDay(start), hasDayPlan));

            } catch (SQLException e) {
                session.setState(DialogState.CONNECTION_TRIP_PLAN_ERROR);
                return new DialogResponse(SQL_ERROR, keyboard.backBuild());
            }

        } catch (IllegalArgumentException e) {
            session.setState(DialogState.CONNECTION_TRIP_PLAN_ERROR);
            return new DialogResponse(WRONG_INTERACTION, keyboard.backBuild());
        }
    }
}
