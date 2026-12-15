package org.example.handler.states.tripPlan.view;

import org.example.handler.StateHandler;
import org.example.paging.tripPlan.DayCallback;
import org.example.response.DialogResponse;
import org.example.response.KeyboardFactory;
import org.example.server.CityServer;
import org.example.server.TripPlanService;
import org.example.session.BotSession;
import org.example.session.DialogState;
import org.example.storage.plans.TripPlan;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;

/**
 * Обработчик состояния выбора города при просмотре плана путешествия
 */
public class SelectCityHandler implements StateHandler {
    /**
     * Сервис для поиска планов поездок.
     */
    private final TripPlanService tripPlanService;

    /**
     * Сервис для поиска города по названию
     */
    private final CityServer cityServer;

    /**
     * Сообщение об ошибке при поиске города
     */
    private static final String FOUND_CITY_ERROR = "Ошибка при поиске города: ";

    /**
     * Сообщение об ошибке базы данных при поиске плана
     */
    private static final String SQL_ERROR = "Ошибка при поиске плана для города, " +
            "повторите попытку позже";

    /**
     * Сообщение, если для введённого города нет плана
     */
    private static final String WRONG_CITY_INPUT = "🖊️ Введите название города, " +
            "для которых существует план на путешествие";

    /**
     * Клавиатуры для ответов бота
     */
    private final KeyboardFactory keyboard = new KeyboardFactory();

    /**
     * Создаёт обработчик выбора города.
     *
     * @param tripPlanService сервис для поиска планов поездок
     * @param cityServer      сервис для поиска города по названию
     */
    public SelectCityHandler(TripPlanService tripPlanService, CityServer cityServer) {
        this.tripPlanService = tripPlanService;
        this.cityServer = cityServer;
    }

    @Override
    public DialogResponse handle(String text, BotSession session) {
        try {
            String city = cityServer.findCityByName(text);

            try {
                TripPlan plan = tripPlanService.findPlan(session.getChatId(), city);

                if (plan == null) {
                    session.setState(DialogState.CONNECTION_TRIP_PLAN_ERROR);
                    return new DialogResponse(WRONG_CITY_INPUT, keyboard.backBuild());
                }

                session.setTripPlan(plan);
                session.setState(DialogState.VIEW_TRIP_PLAN);
                LocalDate start = plan.getStartDate();

                return new PagingDayHandler(tripPlanService).
                        handle(new DayCallback(start).createCallback(), session);

            } catch (SQLException e) {
                session.setState(DialogState.CONNECTION_TRIP_PLAN_ERROR);
                return new DialogResponse(SQL_ERROR, keyboard.backBuild());
            }

        } catch (IOException e) {
            session.setState(DialogState.CONNECTION_TRIP_PLAN_ERROR);
            return new DialogResponse(FOUND_CITY_ERROR + e.getMessage(), keyboard.backBuild());
        }

    }
}
