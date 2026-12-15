package org.example.handler.command.tripPlan;

import org.example.handler.ButtonHandler;
import org.example.response.DialogResponse;
import org.example.response.KeyboardFactory;
import org.example.server.TripPlanService;
import org.example.session.BotSession;
import org.example.session.DialogState;

import java.sql.SQLException;

/**
 * Обработчик кнопки составленные планы
 */
public class CreatedTripPlanHandler implements ButtonHandler {
    /**
     * Сервис для взаимодействия с бд планов на путешествие
     */
    private final TripPlanService service;

    /**
     * Ответное сообщение, которое содержит
     * список городов с планом на путешествие
     */
    private final static String SELECT_CITY = """
            🏖️ Вы составили планы для городов:
            
            %s
            
            ⚖️ Напишите название города, план которого хотите посмотреть""";

    /**
     * Ошибка от бд планов пользователей
     */
    private final static String SQL_ERROR = "🚫 Ошибка при поиске составленных планов, " +
            "повторите попытку позже";

    /**
     * Клавиатура кнопок
     */
    private final KeyboardFactory keyboard = new KeyboardFactory();

    /**
     * Создание обработчика кнопки и сервиса
     *
     * @param service - сервис для взаимодействия с бд планов на путешествие
     */
    public CreatedTripPlanHandler(TripPlanService service) {
        this.service = service;
    }

    @Override
    public DialogResponse execute(BotSession session) {
        try {
            String cities = service.getPlannedCities(session.getChatId());
            session.setState(DialogState.SELECT_CITY_FOR_VIEW_TRIP_PLAN);

            return new DialogResponse(String.format(SELECT_CITY, cities), keyboard.createdTripPlanBuild());
        } catch (SQLException e) {
            session.setState(DialogState.CONNECTION_TRIP_PLAN_ERROR);
            return new DialogResponse(SQL_ERROR, keyboard.backBuild());
        }
    }
}
