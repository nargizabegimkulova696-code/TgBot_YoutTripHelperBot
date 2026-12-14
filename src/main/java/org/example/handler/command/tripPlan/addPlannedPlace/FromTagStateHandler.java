package org.example.handler.command.tripPlan.addPlannedPlace;

import org.example.handler.ButtonHandler;
import org.example.response.DialogResponse;
import org.example.response.KeyboardFactory;
import org.example.server.TripPlanService;
import org.example.session.BotSession;
import org.example.session.DialogState;
import org.example.storage.plans.TripPlan;

import java.sql.SQLException;

/**
 * Обработчик кнопки [в план на путешествие]
 */
public class FromTagStateHandler implements ButtonHandler {
    /**
     * Сервис для взаимодействия с бд планов пользователей
     */
    private final TripPlanService service;

    /**
     * Ошибка от бд планов пользователей
     */
    private static final String SQL_ERROR = "🚫 Не удалось перейти в пункт " +
            "«добавить в план на путешествие». Повторите попытку позднее";

    /**
     * Пользователь захотел добавить место в план на путешествия,
     * но ранее он не составлял план на путешествие для этого города
     */
    private static final String NO_TRIP_PLAN = "🏙️ У вас пока нет плана на путешествие в %s.\n\n" +
            "🖌️ Хотите составить план?";

    /**
     * Пользователю нужно выбрать номер места, которое он хочет добавить в план
     */
    private static final String ANSWER = "➕ Напишите номер места, которое хотите добавить в план";

    /**
     * Клавиатура кнопок
     */
    private final KeyboardFactory keyboard = new KeyboardFactory();

    /**
     * Создание обработчика кнопки [в план на путешествие]
     *
     * @param service - сервис для взаимодействия с бд планов пользователей
     */
    public FromTagStateHandler(TripPlanService service) {
        this.service = service;
    }

    @Override
    public DialogResponse execute(BotSession session) {
        try {
            TripPlan plan = service.findPlan(session.getChatId(), session.getCity());

            if (plan == null) {
                return new DialogResponse(String.format(NO_TRIP_PLAN, session.getCity()),
                        keyboard.createPlanBuilder());
            }

            session.setTripPlan(plan);
            session.setState(DialogState.ADD_PLANNED_PLACE_FROM_TAG_STATE);

            return new DialogResponse(ANSWER, keyboard.backBuild());
        } catch (SQLException e) {
            session.setState(DialogState.CONNECTION_TRIP_PLAN_ERROR);
            return new DialogResponse(SQL_ERROR, keyboard.backBuild());
        }
    }
}
