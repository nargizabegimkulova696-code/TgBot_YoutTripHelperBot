package org.example.handler.states.tripPlan.addPlannedPlace.fromTag;

import org.example.command.places.Place;
import org.example.handler.StateHandler;
import org.example.response.DialogResponse;
import org.example.response.KeyboardFactory;
import org.example.server.TripServer;
import org.example.session.BotSession;
import org.example.session.DialogState;
import org.example.storage.plans.PlannedPlace;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Обработчик состояния выбора места из списка мест по тегу при добавлении
 * места в план путешествия
 */
public class InTagStateHandler implements StateHandler {
    /**
     * Сервис для поиска мест из списка по тегу
     */
    private final TripServer tripServer;

    /**
     * Сообщение, если введённый текст не является числом
     */
    private static final String WRONG_INPUT = "🚫 Ошибка. Введите номер места, " +
            "которое хотите добавить в план";

    /**
     * Сообщение об ошибке при поиске места в списке
     */
    private static final String FIND_PLACE_ERROR = "🚫 Ошибка при поиске места в списке мест. " +
            "Повторите попытку позднее";

    /**
     * Сообщение, если места с введённым номером нет в списке
     */
    private static final String NUMBER_ERROR = "🚫 Ошибка. Вводить номер места нужно из списка мест";

    /**
     * Шаблон вопроса о том, на какой день добавить место
     */
    private static final String QWN = "➕ На какой день добавить %s ?";

    /**
     * Клавиатуры для ответов бота
     */
    private final KeyboardFactory keyboard = new KeyboardFactory();

    /**
     * Создаёт обработчик выбора места из списка по тегу.
     *
     * @param tripServer сервис для поиска мест из списка по тегу
     */
    public InTagStateHandler(TripServer tripServer) {
        this.tripServer = tripServer;
    }

    @Override
    public DialogResponse handle(String text, BotSession session) {
        try {
            int num = Integer.parseInt(text);

            try {
                Place place = tripServer.findPlace(session.getChatId(),
                        session.getCity(), session.getTag(), num);

                if (place == null) {
                    session.setState(DialogState.CONNECTION_TRIP_PLAN_ERROR);
                    return new DialogResponse(NUMBER_ERROR, keyboard.backBuild());
                }

                LocalDate start = session.getTripPlan().getStartDate();
                LocalDate end = session.getTripPlan().getEndDate();
                int period = (int) ChronoUnit.DAYS.between(start, end) + 1;

                //0L и start дата заглушки, чтобы создать планируемое место
                PlannedPlace plannedPlace = new PlannedPlace(0L, start,
                        session.getCategory(), place.getName(), place.getAddress());
                session.setPlannedPlace(plannedPlace);

                session.setState(DialogState.SELECT_DATE_TO_ADD_PLANNED_PLACE_FROM_TAG);
                return new DialogResponse(String.format(QWN, place.getName()), keyboard.daysBuilder(start, period));
            } catch (IOException | SQLException e) {
                session.setState(DialogState.CONNECTION_TRIP_PLAN_ERROR);
                return new DialogResponse(FIND_PLACE_ERROR, keyboard.backBuild());
            }

        } catch (NumberFormatException e) {
            session.setState(DialogState.CONNECTION_TRIP_PLAN_ERROR);
            return new DialogResponse(WRONG_INPUT, keyboard.backBuild());
        }
    }
}
