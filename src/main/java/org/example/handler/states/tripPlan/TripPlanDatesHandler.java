package org.example.handler.states.tripPlan;

import org.example.handler.StateHandler;
import org.example.response.DialogResponse;
import org.example.response.KeyboardFactory;
import org.example.server.TripPlanService;
import org.example.session.BotSession;
import org.example.session.DialogState;
import org.example.storage.plans.TripPlan;

import java.sql.SQLException;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Обработчик ввода периода планируемого путешествия
 */
public class TripPlanDatesHandler implements StateHandler {
    /**
     * Формат периода: дд.мм - дд.мм (пример: 12.10 - 20.10)
     */
    private final Pattern PERIOD = Pattern.compile("(\\d{1,2})\\.(\\d{1,2})\\s*[-]\\s*(\\d{1,2})\\.(\\d{1,2})");

    /**
     * Введенная дата не соответствует формату
     */
    private static final String WRONG_DATES_FORMAT = "✖️ Формат даты введен неверно. " +
            "Напишите период в формате дд.мм-дд.мм (длина периода не более 10 дней)";

    /**
     * Пользователь ввел дату, подходящую под формат, но несуществующую (например 40.31)
     */
    private final static String DATES_IS_NOT_EXIST = "✖️ Такой даты не существует. " +
            "Напишите период в формате дд.мм - дд.мм.";

    /**
     * Планировать путешествия можно на период не больше 10 дней
     */
    private final static String PERIOD_LIMIT = "📏 Превышена длина периода. " +
            "Напишите период (длина периода не более 10 дней) в формате дд.мм - дд.мм";

    /**
     * Ошибка от бд при добавлении плана
     */
    private final static String DB_EXCEPTION = "Ошибка при создании плана, " +
            "повторите попытку позднее";

    /**
     * После ввода корректной даты, пользователь выбирает день
     */
    private final static String ANSWER = "Выберете день, который хотите спланировать 👇";

    /**
     * Максимальна длина периода
     */
    private static final int MAX_DAYS = 10;

    /**
     * Клавиатура кнопок
     */
    private final KeyboardFactory keyboard = new KeyboardFactory();

    /**
     * Сервис для взаимодействия с бд планов пользователей
     */
    private final TripPlanService service;

    /**
     * Создает обработчика дат путешествия
     *
     * @param service - для взаимодействия с бд пользователей
     */
    public TripPlanDatesHandler(TripPlanService service) {
        this.service = service;
    }

    @Override
    public DialogResponse handle(String text, BotSession session) {
        Matcher matcher = PERIOD.matcher(text.trim());
        if (!matcher.matches()) {
            return new DialogResponse(WRONG_DATES_FORMAT, keyboard.backBuild());
        }

        LocalDate today = LocalDate.now();
        LocalDate start;
        LocalDate end;
        try {
            start = LocalDate.of(today.getYear(), Integer.parseInt(matcher.group(2)),
                    Integer.parseInt(matcher.group(1)));
            if (start.isBefore(today)) {
                start = start.plusYears(1);
            }

            end = LocalDate.of(today.getYear(), Integer.parseInt(matcher.group(4)),
                    Integer.parseInt(matcher.group(3)));
            if (end.isBefore(start)) {
                end = end.plusYears(1);
            }
        } catch (DateTimeException e) {
            return new DialogResponse(DATES_IS_NOT_EXIST, keyboard.backBuild());
        }

        long period = ChronoUnit.DAYS.between(start, end) + 1;
        if (period > MAX_DAYS) {
            return new DialogResponse(PERIOD_LIMIT, keyboard.backBuild());
        }

        try {
            TripPlan plan = service.createPlan(session.getChatId(),
                    session.getTripPlan().getCity(), start, end);
            session.setTripPlan(plan);

            session.setState(DialogState.CHOOSING_DAY);
            return new DialogResponse(ANSWER, keyboard.daysBuilder(start, (int) period));
        } catch (SQLException e) {
            session.setState(DialogState.CONNECTION_TRIP_PLAN_ERROR);
            return new DialogResponse(DB_EXCEPTION, keyboard.backBuild());
        }
    }
}
