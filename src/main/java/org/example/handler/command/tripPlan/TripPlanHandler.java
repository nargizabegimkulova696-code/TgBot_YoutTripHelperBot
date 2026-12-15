package org.example.handler.command.tripPlan;

import org.example.handler.ButtonHandler;
import org.example.response.DialogResponse;
import org.example.response.KeyboardFactory;
import org.example.server.TripPlanService;
import org.example.session.BotSession;
import org.example.session.DialogState;

import java.sql.SQLException;

/**
 * Обработчик /plans и [планы путешествий]
 */
public class TripPlanHandler implements ButtonHandler {
    /**
     * Сервис для работы с бд планов пользователей
     */
    private final TripPlanService service;

    /**
     * Создание обработчика и сервиса
     *
     * @param service - сервис для взаимодействия с бд планов пользователей
     */
    public TripPlanHandler(TripPlanService service) {
        this.service = service;
    }

    /**
     * Сообщение пользователю при переходе в планы путешествий
     */
    private static final String WELCOME = "🌍 Добро пожаловать в раздел составления плана на отпуск. " +
            "Выберете кнопку, чтобы продолжить 👇";

    /**
     * Сообщение пользователю, если бд вернула ошибку
     */
    private static final String ERROR = "🚫 Ошибка подключение, " +
            "повторите попытку позже";

    /**
     * Клавиатура кнопок
     */
    private final KeyboardFactory keyboard = new KeyboardFactory();

    @Override
    public DialogResponse execute(BotSession session) {
        try {
            boolean flag = service.hasUserPlans(session.getChatId());

            return new DialogResponse(WELCOME, keyboard.tripPlanBuild(flag));
        } catch (SQLException e) {
            session.setState(DialogState.CONNECTION_TRIP_PLAN_ERROR);
            return new DialogResponse(ERROR, keyboard.backBuild());
        }

    }

}
