package org.example.handler.states.tripPlan.addPlannedPlace;

import org.example.command.places.Place;
import org.example.handler.StateHandler;
import org.example.paging.tripPlan.DayCallback;
import org.example.response.DialogResponse;
import org.example.response.KeyboardFactory;
import org.example.server.TripPlanService;
import org.example.server.TripServer;
import org.example.session.BotSession;
import org.example.session.DialogState;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;

/**
 * Обработчик состояния добавления места из списка мест
 */
public class SelectPlaceHandler implements StateHandler {
    /**
     * Сервис для добавления мест в план путешествия
     */
    private final TripPlanService tripPlanService;

    /**
     * Сервис для поиска мест из списка по тегу
     */
    private final TripServer tripServer;

    /**
     * Сообщение, если введённый текст не является числом
     */
    private final static String NOT_A_NUMBER = "✖️ Неверный формат ввода. Введите номер места";

    /**
     * Сообщение об ошибке при поиске места
     */
    private final static String CONNECTION_ERROR = "Не удалось найти место, повторите попытку позже";

    /**
     * Сообщение, если введённый номер выходит за границы списка мест
     */
    private final static String NUMBER_LIMIT_ERROR = "🚫 Выход за границу списка мест. " +
            "Введите номер места из спика";

    /**
     * Сообщение об успешном добавлении места в план
     */
    private final static String PLACE_IS_ADDED = "☑️ Место успешно добавлено в план, выберете следующий пункт:";

    /**
     * Сообщение, если место не удалось добавить в план
     */
    private final static String PLACE_NOT_ADD = "✖️ Не удалось добавить место в план, повторите попытку позже";

    /**
     * Клавиатуры для ответов бота
     */
    private final KeyboardFactory keyboard = new KeyboardFactory();

    /**
     * Создаёт обработчик добавления места из списка.
     *
     * @param tripPlanService сервис для добавления мест в план путешествия
     * @param tripServer      сервис для поиска мест из списка по тегу
     */
    public SelectPlaceHandler(TripPlanService tripPlanService, TripServer tripServer) {
        this.tripPlanService = tripPlanService;
        this.tripServer = tripServer;
    }

    @Override
    public DialogResponse handle(String text, BotSession session) {
        try {
            int number = Integer.parseInt(text);

            try {
                Place place = tripServer.findPlace(session.getChatId(), session.getTripPlan().getCity(),
                        session.getTag(), number);

                if (place == null) {
                    session.setState(DialogState.CONNECTION_TRIP_PLAN_ERROR);
                    return new DialogResponse(NUMBER_LIMIT_ERROR, keyboard.backBuild());
                }

                long chatId = session.getChatId();
                long planId = session.getTripPlan().getId();
                LocalDate date = session.getPlannedPlace().getDate();
                String category = session.getPlannedPlace().getCategory();

                boolean resultAdded = tripPlanService.addPlannedPlace(chatId, planId, date, category, place);

                if (resultAdded) {
                    session.setState(DialogState.SELECT_CATEGORY_FOR_PLACES);
                    return new DialogResponse(PLACE_IS_ADDED,
                            keyboard.plannedPlaceIsAddedBuilder(new DayCallback(date).createCallback()));
                }

                session.setState(DialogState.CONNECTION_TRIP_PLAN_ERROR);
                return new DialogResponse(PLACE_NOT_ADD, keyboard.backBuild());
            } catch (IOException | SQLException e) {
                session.setState(DialogState.CONNECTION_TRIP_PLAN_ERROR);
                return new DialogResponse(CONNECTION_ERROR, keyboard.backBuild());
            }

        } catch (NumberFormatException e) {
            session.setState(DialogState.CONNECTION_TRIP_PLAN_ERROR);
            return new DialogResponse(NOT_A_NUMBER, keyboard.backBuild());
        }
    }

}
