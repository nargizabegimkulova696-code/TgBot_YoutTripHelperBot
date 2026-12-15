package org.example.handler.states.tripPlan.addPlannedPlace;

import org.example.command.places.Place;
import org.example.handler.StateHandler;
import org.example.paging.tripPlan.DayCallback;
import org.example.response.DialogResponse;
import org.example.response.KeyboardFactory;
import org.example.server.TripPlanService;
import org.example.session.BotSession;
import org.example.session.DialogState;

import java.sql.SQLException;
import java.time.LocalDate;

/**
 * Обработчик состояния, в котором пользователь добавляет свое место в план
 */
public class OwnPlaceHandler implements StateHandler {
    /**
     * Сервис для добавления места пользователя в бд планов пользователей
     */
    private final TripPlanService service;

    /**
     * Формат ввода названия места: Название, Адрес.
     * При split(",") в массиве строк должно содержаться две строки
     */
    private static final int PLACE_PARTS = 2;

    /**
     * Пользователь ввел название место не в правильном формате
     * либо что-то другое
     */
    private static final String WRONG_INPUT = "🖊️ Введите название места в формате: Название, Адрес";

    /**
     * Ошибка от бд при добавлении места в план
     */
    private static final String SQL_ERROR = "Ошибка при добавлении места, повторите попытку позже";

    /**
     * Место добавлено в бд
     */
    private static final String PLACE_ADDED = "☑️ Место успешно добавлено в план, выберете следующий пункт:";

    /**
     * Место не было добавлено в бд, но это и не ошибка от бд
     */
    private static final String PLACE_NOT_ADD = "✖️ Не удалось добавить место в план, повторите попытку позже";

    /**
     * Клавиатура кнопок
     */
    private final KeyboardFactory keyboard = new KeyboardFactory();

    /**
     * Создает обработчик состояния добавления собственного места в план
     *
     * @param service - сервис для взаимодействия с бд планов пользователей
     */
    public OwnPlaceHandler(TripPlanService service) {
        this.service = service;
    }

    @Override
    public DialogResponse handle(String text, BotSession session) {
        String[] placeParts = text.split(",");

        if (placeParts.length != PLACE_PARTS) {
            return new DialogResponse(WRONG_INPUT, keyboard.backBuild());
        }

        String name = placeParts[0];
        String address = placeParts[1];
        LocalDate date = session.getPlannedPlace().getDate();
        Place place = new Place(name, address);

        try {
            boolean result = service.addPlannedPlace(session.getChatId(), session.getTripPlan().getId(),
                    date, session.getPlannedPlace().getCategory(), place);

            if (result) {
                session.setState(DialogState.SELECT_CATEGORY_FOR_PLACES);
                return new DialogResponse(PLACE_ADDED,
                        keyboard.plannedPlaceIsAddedBuilder(new DayCallback(date).createCallback()));
            }

            session.setState(DialogState.CONNECTION_TRIP_PLAN_ERROR);
            return new DialogResponse(PLACE_NOT_ADD, keyboard.backBuild());
        } catch (SQLException e) {
            session.setState(DialogState.CONNECTION_TRIP_PLAN_ERROR);
            return new DialogResponse(SQL_ERROR, keyboard.backBuild());
        }
    }
}
