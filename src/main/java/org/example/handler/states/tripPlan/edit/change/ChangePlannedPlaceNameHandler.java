package org.example.handler.states.tripPlan.edit.change;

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

/**
 * Обработчик изменения названия места в плане путешествия
 */
public class ChangePlannedPlaceNameHandler implements StateHandler {
    /**
     * Сервис для редактирования мест в плане путешествия
     */
    private final TripPlanService tripPlanService;

    /**
     * Сообщение, если название не удалось изменить
     */
    private static final String SQL_OR_EDIT_ERROR = "Не удалось изменить название места, " +
            "повторите попытку позже";

    /**
     * Сообщение об успешном изменении названия
     */
    private static final String EDIT = "Название места успешно изменено\n\n";

    /**
     * Клавиатуры для ответов бота
     */
    private final KeyboardFactory keyboard = new KeyboardFactory();

    /**
     * Создаёт обработчик изменения названия места.
     *
     * @param tripPlanService сервис для редактирования мест в плане путешествия
     */
    public ChangePlannedPlaceNameHandler(TripPlanService tripPlanService) {
        this.tripPlanService = tripPlanService;
    }

    @Override
    public DialogResponse handle(String text, BotSession session) {
        try {
            session.getPlannedPlace().setName(text);

            long chatId = session.getChatId();
            long planId = session.getTripPlan().getId();
            long placeId = session.getPlannedPlace().getId();
            PlannedPlace place = session.getPlannedPlace();

            boolean edit = tripPlanService.editPlannedPlace(chatId, planId, placeId, place);

            session.setState(DialogState.VIEW_TRIP_PLAN);

            DialogResponse response = new PagingDayHandler(tripPlanService).
                    handle(new DayCallback(place.getDate()).createCallback(), session);

            if (edit) {
                return new DialogResponse(EDIT + response.getAnswer(),
                        response.getListOfCommands());
            }

            return new DialogResponse(SQL_OR_EDIT_ERROR + "\n\n" + response.getAnswer(),
                    response.getListOfCommands());
        } catch (SQLException e) {
            session.setState(DialogState.CONNECTION_TRIP_PLAN_ERROR);
            return new DialogResponse(SQL_OR_EDIT_ERROR, keyboard.backBuild());
        }
    }
}
