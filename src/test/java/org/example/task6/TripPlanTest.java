package org.example.task6;

import org.example.handler.states.tripPlan.TripPlanDatesHandler;
import org.example.response.Button;
import org.example.response.DialogResponse;
import org.example.server.TripPlanService;
import org.example.session.BotSession;
import org.example.session.DialogState;
import org.example.storage.plans.TripPlan;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Проверка периода поездки при создании плана
 */
public class TripPlanTest {
    /**
     * Сессия пользователя
     */
    private final BotSession session = new BotSession(1L);

    /**
     * Сервис планов с хранилищем в памяти
     */
    private final TripPlanService plans = new TripPlanService(new FakeTripPlanStorage());

    /**
     * Возвращает действия кнопок в порядке отображения
     */
    private List<String> buttons(DialogResponse response) {
        return response.getListOfCommands().stream().flatMap(List::stream)
                .map(Button::getCallBackData).toList();
    }

    /**
     * Ошибочный период оставляет пользователя на шаге ввода дат
     */
    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "январь|✖️ Формат даты введен неверно. Напишите период в формате дд.мм-дд.мм (длина периода не более 10 дней)",
            "31.11-01.12|✖️ Такой даты не существует. Напишите период в формате дд.мм - дд.мм.",
            "21.12-31.12|📏 Превышена длина периода. Напишите период (длина периода не более 10 дней) в формате дд.мм - дд.мм"
    })
    void testInvalidDates(String input, String expected) {
        session.setState(DialogState.WAITING_FOR_TRIP_PLAN_DATES);
        session.setTripPlan(new TripPlan("Казань"));
        DialogResponse response = new TripPlanDatesHandler(plans).handle(input, session);
        Assertions.assertEquals(expected, response.getAnswer());
        Assertions.assertEquals(List.of("cat:back"), buttons(response));
        Assertions.assertEquals(DialogState.WAITING_FOR_TRIP_PLAN_DATES, session.getState());
        Assertions.assertNull(session.getTripPlan().getStartDate());
    }

    /**
     * Для поездки через Новый год отображаются оба дня
     */
    @Test
    void testDatesAcrossNewYear() {
        session.setTripPlan(new TripPlan("Казань"));
        session.setState(DialogState.WAITING_FOR_TRIP_PLAN_DATES);
        int year = LocalDate.now().getYear();
        DialogResponse response = new TripPlanDatesHandler(plans).handle("31.12-01.01", session);
        Assertions.assertEquals(List.of("day:" + year + ":12:31", "day:" + (year + 1) + ":1:1", "cat:back"), buttons(response));
        Assertions.assertEquals(LocalDate.of(year, 12, 31), session.getTripPlan().getStartDate());
        Assertions.assertEquals(LocalDate.of(year + 1, 1, 1), session.getTripPlan().getEndDate());
        Assertions.assertEquals(DialogState.CHOOSING_DAY, session.getState());
    }

    /**
     * Периоды в один и десять дней дают по кнопке на каждый день поездки
     */
    @ParameterizedTest
    @CsvSource({"31.12-31.12, 31", "22.12-31.12, 22"})
    void testAllowedPeriodLimits(String input, int firstDay) {
        session.setTripPlan(new TripPlan("Казань"));
        session.setState(DialogState.WAITING_FOR_TRIP_PLAN_DATES);
        LocalDate today = LocalDate.now();
        LocalDate start = LocalDate.of(today.getYear(), 12, firstDay);
        if (start.isBefore(today)) {
            start = start.plusYears(1);
        }
        LocalDate end = LocalDate.of(start.getYear(), 12, 31);
        List<String> expected = new ArrayList<>();
        for (int day = firstDay; day <= 31; day++) {
            expected.add("day:" + start.getYear() + ":12:" + day);
        }
        expected.add("cat:back");

        DialogResponse response = new TripPlanDatesHandler(plans).handle(input, session);
        Assertions.assertEquals(expected, buttons(response));
        Assertions.assertEquals(start, session.getTripPlan().getStartDate());
        Assertions.assertEquals(end, session.getTripPlan().getEndDate());
        Assertions.assertEquals(DialogState.CHOOSING_DAY, session.getState());
    }
}
