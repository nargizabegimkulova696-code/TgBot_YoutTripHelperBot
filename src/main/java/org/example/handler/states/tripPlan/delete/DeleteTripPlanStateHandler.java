package org.example.handler.states.tripPlan.delete;

import org.example.handler.StateHandler;
import org.example.handler.command.tripPlan.CreatedTripPlanHandler;
import org.example.response.DialogResponse;
import org.example.response.KeyboardFactory;
import org.example.server.CityServer;
import org.example.server.TripPlanService;
import org.example.session.BotSession;
import org.example.session.DialogState;
import org.example.storage.plans.TripPlan;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Обработчик состояния удаления плана путешествия
 */
public class DeleteTripPlanStateHandler implements StateHandler {
    /**
     * Сервис для поиска и удаления планов поездок
     */
    private final TripPlanService tripPlanService;

    /**
     * Сервис для поиска города по названию
     */
    private final CityServer cityServer;

    /**
     * Префикс сообщения об ошибке при поиске города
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
    private static final String WRONG_CITY_INPUT = "Введите название города, " +
            "для которых существует план на путешествие";

    /**
     * Шаблон сообщения об успешном удалении плана
     */
    private static final String DELETE = "🚮 План для города %s удален\n\n";

    /**
     * Сообщение, если план не удалось удалить
     */
    private static final String DELETE_ERROR = "Не удалось удалить план для города, " +
            "повторите попытку позднее";

    /**
     * Клавиатуры для ответов бота
     */
    private final KeyboardFactory keyboard = new KeyboardFactory();

    /**
     * Создаёт обработчик удаления плана путешествия.
     *
     * @param tripPlanService сервис для поиска и удаления планов поездок
     * @param cityServer      сервис для поиска города по названию
     */
    public DeleteTripPlanStateHandler(TripPlanService tripPlanService, CityServer cityServer) {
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

                try {
                    boolean delete = tripPlanService.deletePlan(session.getChatId(), plan.getId());

                    DialogResponse response = new CreatedTripPlanHandler(tripPlanService).execute(session);

                    if (delete) {
                        return new DialogResponse(
                                String.format(DELETE, plan.getCity()) + response.getAnswer(),
                                response.getListOfCommands());
                    }

                    return new DialogResponse(
                            DELETE_ERROR + "\n\n" + response.getAnswer(),
                            response.getListOfCommands());
                } catch (SQLException e) {
                    session.setState(DialogState.CONNECTION_TRIP_PLAN_ERROR);
                    return new DialogResponse(DELETE_ERROR, keyboard.backBuild());
                }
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
