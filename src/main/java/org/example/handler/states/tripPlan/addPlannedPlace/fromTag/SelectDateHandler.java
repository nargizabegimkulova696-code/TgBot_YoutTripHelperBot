package org.example.handler.states.tripPlan.addPlannedPlace.fromTag;

import org.example.command.places.Place;
import org.example.handler.StateHandler;
import org.example.handler.states.TagHandler;
import org.example.paging.tripPlan.DayCallback;
import org.example.response.DialogResponse;
import org.example.response.KeyboardFactory;
import org.example.server.TripPlanService;
import org.example.server.TripServer;
import org.example.session.BotSession;
import org.example.session.DialogState;

import java.sql.SQLException;

/**
 * Обработчик состояния выбора дня при добавлении места из списка по тегу
 * в план путешествия
 */
public class SelectDateHandler implements StateHandler {
    /**
     * Сервис для добавления мест в план путешествия
     */
    private final TripPlanService tripPlanService;

    /**
     * Сервис для поиска мест из списка по тегу
     */
    private final TripServer tripServer;

    /**
     * Сообщение, если место не удалось добавить в план
     */
    private final static String SQL_OR_ADD_ERROR = "Не удалось добавить место в план. " +
            "Повторите попытку позднее";

    /**
     * Шаблон сообщения об успешном добавлении места в план
     */
    private final static String PLACE_IS_ADD = "☑️ %s добавлено в план 📆 на день %s\nв пункт %s\n\n";

    /**
     * Клавиатуры для ответов бота
     */
    private final KeyboardFactory keyboard = new KeyboardFactory();

    /**
     * Создаёт обработчик выбора дня для добавления места.
     *
     * @param tripPlanService сервис для добавления мест в план путешествия
     * @param tripServer      сервис для поиска мест из списка по тегу
     */
    public SelectDateHandler(TripPlanService tripPlanService, TripServer tripServer) {
        this.tripPlanService = tripPlanService;
        this.tripServer = tripServer;
    }

    @Override
    public DialogResponse handle(String text, BotSession session) {
        try {
            DayCallback dayCallback = new DayCallback(text);

            try {
                String placeName = session.getPlannedPlace().getName();
                String category = session.getPlannedPlace().getCategory();

                Place place = new Place(placeName,
                        session.getPlannedPlace().getAddress());

                boolean resultAdd = tripPlanService.addPlannedPlace(session.getChatId(),
                        session.getTripPlan().getId(),
                        dayCallback.getDate(),
                        category,
                        place);

                if (resultAdd) {
                    String item;

                    switch (category) {
                        case "food" -> {
                            session.setState(DialogState.CATEGORY_FOOD);
                            item = "«🍲 Места, где можно поесть»";
                        }
                        case "culture" -> {
                            session.setState(DialogState.CATEGORY_CULTURE);
                            item = "«🏛️ Места, где можно окультуриться»";
                        }
                        case "attractions" -> {
                            session.setState(DialogState.CATEGORY_ATTRACTIONS);
                            item = "«🎢 Места, где можно развлечься»";
                        }

                        default -> {
                            item = "";
                        }
                    }

                    String answer = String.format(PLACE_IS_ADD, placeName, dayCallback.createData(), item);

                    DialogResponse response = new TagHandler(tripServer).handle(session.getTag(), session);

                    return new DialogResponse(answer + response.getAnswer(), response.getListOfCommands());
                }

                session.setState(DialogState.CONNECTION_TRIP_PLAN_ERROR);
                return new DialogResponse(SQL_OR_ADD_ERROR, keyboard.backBuild());
            } catch (SQLException e) {
                session.setState(DialogState.CONNECTION_TRIP_PLAN_ERROR);
                return new DialogResponse(SQL_OR_ADD_ERROR, keyboard.backBuild());
            }
        } catch (IllegalArgumentException e) {
            session.setState(DialogState.CONNECTION_TRIP_PLAN_ERROR);
            return new DialogResponse(e.getMessage(), keyboard.backBuild());
        }
    }
}
