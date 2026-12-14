package org.example.handler.states.tripPlan;

import org.apache.commons.lang3.StringUtils;
import org.example.handler.StateHandler;
import org.example.handler.states.tripPlan.view.SelectCityHandler;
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
 * Обработчик состояния, в котором бот ждет название города для плана на путешествие
 */
public class TripPlanCityHandler implements StateHandler {
    /**
     * Сервер для проверки, что введенное значение является городом
     */
    private final CityServer cityServer;

    /**
     * Сервер для запросов к бд планов пользователей
     */
    private final TripPlanService tripPlanService;

    /**
     * Если пользователь ввел название города,
     * то далее ему нужно ввести даты планируемого путешествия
     */
    private static final String ASK_DATES = "📅 На какие даты планируете путешествие? " +
            "Напишите период в формате дд.мм-дд.мм (длина периода не более 10 дней)";

    /**
     * Если ошибки от api не было, но название города оказалось пустой строкой
     */
    private static final String NOT_CITY_INPUT = "🔍 Город не найден";

    /**
     * На город пользователь не может составить несколько планов
     */
    private static final String CITY_HAS_PLAN = "🗂️ План на этот город уже составлен, " +
            "можете перейти в его просмотр 👇";

    /**
     * Callback кнопки при переходе в составленный план на город
     */
    private static final String CALLBACK = "com:move_to_trip_plan";

    /**
     * Ошибка от бд при поиске плана
     */
    private static final String SQL_ERROR = "Ошибка от бд, повторите попытку позднее";

    /**
     * При поиске города возникла ошибка от api
     */
    private static final String API_ERROR = "При поиске города произошла ошибка: ";

    /**
     * Клавиатура кнопок
     */
    private final KeyboardFactory keyboard = new KeyboardFactory();

    /**
     * Конструктор обработчика состояния
     *
     * @param cityServer - сервер для проверки, что сообщение пользователя - название города
     */
    public TripPlanCityHandler(TripPlanService tripPlanService, CityServer cityServer) {
        this.tripPlanService = tripPlanService;
        this.cityServer = cityServer;
    }

    @Override
    public DialogResponse handle(String text, BotSession session) {
        if (text.equals(CALLBACK)) {
            return new SelectCityHandler(tripPlanService, cityServer)
                    .handle(session.getTripPlan().getCity(), session);
        }

        try {
            String city = cityServer.findCityByName(text);
            if (StringUtils.isNotBlank(city)) {
                session.setTripPlan(new TripPlan(city));

                try {

                    if (tripPlanService.findPlan(session.getChatId(), city) != null) {
                        return new DialogResponse(CITY_HAS_PLAN, keyboard.cityHasTripPlan());
                    }

                } catch (SQLException e) {
                    session.setState(DialogState.CONNECTION_TRIP_PLAN_ERROR);
                    return new DialogResponse(SQL_ERROR, keyboard.backBuild());
                }

                session.setState(DialogState.WAITING_FOR_TRIP_PLAN_DATES);

                return new DialogResponse(ASK_DATES, keyboard.backBuild());
            }
            return new DialogResponse(NOT_CITY_INPUT, keyboard.backBuild());
        } catch (IOException e) {
            return new DialogResponse(API_ERROR + e.getMessage(), keyboard.backBuild());
        }
    }
}
