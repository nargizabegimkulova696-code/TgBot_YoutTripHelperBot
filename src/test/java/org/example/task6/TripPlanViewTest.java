package org.example.task6;

import org.example.command.city.City;
import org.example.command.city.CityProvider;
import org.example.command.places.Place;
import org.example.handler.command.tripPlan.CreatedTripPlanHandler;
import org.example.handler.states.tripPlan.DoneButtonHandler;
import org.example.handler.states.tripPlan.delete.DeleteTripPlanStateHandler;
import org.example.handler.states.tripPlan.delete.plannedPlace.DeletePlannedPlaceStateHandler;
import org.example.handler.states.tripPlan.edit.EditPlannedPlaceStateHandler;
import org.example.handler.states.tripPlan.edit.change.ChangePlannedPlaceAddressHandler;
import org.example.handler.states.tripPlan.edit.change.ChangePlannedPlaceNameHandler;
import org.example.handler.states.tripPlan.view.PagingDayHandler;
import org.example.handler.states.tripPlan.view.SelectCityHandler;
import org.example.response.Button;
import org.example.response.DialogResponse;
import org.example.server.CityServer;
import org.example.server.TripPlanService;
import org.example.session.BotSession;
import org.example.session.DialogState;
import org.example.storage.plans.PlannedPlace;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Просмотр, завершение и изменение плана путешествия
 */
public class TripPlanViewTest {
    /**
     * Сессия пользователя
     */
    private final BotSession session = new BotSession(1L);

    /**
     * Сервис планов с хранилищем в памяти
     */
    private final TripPlanService plans = new TripPlanService(new FakeTripPlanStorage());

    /**
     * Первый день поездки
     */
    private final LocalDate first = LocalDate.of(2028, 1, 10);

    /**
     * Тестовый каталог городов
     */
    private final CityProvider cities = name -> new City("",
            List.of("Москва", "Казань").contains(name) ? name : "",
            "", "", "", "", "");

    /**
     * Поиск города для диалога
     */
    private final CityServer cityServer = new CityServer(cities, cities);

    /**
     * Отступ перед местом в плане дня
     */
    private final String indent = "\t".repeat(7);

    /**
     * Первый день поездки в порядке показа категорий
     */
    private final String firstDay = "📆 День 10.1\n\n🍲 Места, где можно поесть:\n" + indent
            + "1) Ива, Садовая\n\n🏛️ Места, где можно окультуриться:\n" + indent + "2) Музей, Кремль";


    /**
     * Открывает страницу указанного дня
     */
    private DialogResponse page(String day) {
        return new PagingDayHandler(plans).handle(day, session);
    }

    /**
     * Возвращает действия кнопок в порядке отображения
     */
    private List<String> buttons(DialogResponse response) {
        return response.getListOfCommands().stream().flatMap(List::stream)
                .map(Button::getCallBackData).toList();
    }

    /**
     * Готовит первый день с музеем и кафе в порядке добавления
     */
    private void prepareFirstDay() throws SQLException {
        session.setTripPlan(plans.createPlan(session.getChatId(), "Казань", first, first.plusDays(1)));
        long planId = session.getTripPlan().getId();
        plans.addPlannedPlace(session.getChatId(), planId, first, "culture", new Place("Музей", "Кремль"));
        plans.addPlannedPlace(session.getChatId(), planId, first, "food", new Place("Ива", "Садовая"));
        session.setPlannedPlace(new PlannedPlace(first));
    }

    /**
     * Просмотр города открывает первый день с нумерацией по категориям
     */
    @Test
    void testViewPlanByDay() throws SQLException {
        prepareFirstDay();
        plans.addPlannedPlace(session.getChatId(), session.getTripPlan().getId(), first.plusDays(1),
                "food", new Place("Липа", "Полевая"));
        session.setTripPlan(null);
        session.setState(DialogState.SELECT_CITY_FOR_VIEW_TRIP_PLAN);
        DialogResponse response = new SelectCityHandler(plans, cityServer).handle("Казань", session);
        Assertions.assertEquals(firstDay, response.getAnswer());
        Assertions.assertEquals(List.of("day:2028:1:11", "edit|day:2028:1:10", "delete|day:2028:1:10",
                "com:created_plans"), buttons(response));
        DialogResponse secondDay = page("day:2028:1:11");
        Assertions.assertEquals("📆 День 11.1\n\n🍲 Места, где можно поесть:\n" + indent + "1) Липа, Полевая",
                secondDay.getAnswer());
        Assertions.assertEquals(firstDay, page("day:2028:1:10").getAnswer());
        Assertions.assertEquals(DialogState.VIEW_TRIP_PLAN, session.getState());
    }

    /**
     * После заполнения первого дня бот предлагает оставшийся день
     */
    @Test
    void testFinishFirstDay() throws SQLException {
        prepareFirstDay();
        session.setState(DialogState.SELECT_CATEGORY_FOR_PLACES);
        DialogResponse response = new DoneButtonHandler(plans).handle("com:done|day:2028:1:10", session);
        Assertions.assertEquals(List.of("day:2028:1:11", "com:complete_trip_plan"), buttons(response));
        Assertions.assertEquals(DialogState.CHOOSING_DAY, session.getState());
    }

    /**
     * При готовности последнего дня бот открывает итог поездки
     */
    @Test
    void testFinishAllDays() throws SQLException {
        prepareFirstDay();
        plans.addPlannedPlace(session.getChatId(), session.getTripPlan().getId(), first.plusDays(1),
                "culture", new Place("Театр", "Центр"));
        session.setState(DialogState.SELECT_CATEGORY_FOR_PLACES);
        DialogResponse response = new DoneButtonHandler(plans).handle("com:done|day:2028:1:11", session);
        Assertions.assertEquals("🏞️ Итоговый план путешествия:\n\n" + firstDay, response.getAnswer());
        Assertions.assertEquals(DialogState.VIEW_TRIP_PLAN, session.getState());
    }

    /**
     * Новое название музея отображается в плане с прежним адресом
     */
    @Test
    void testChangePlaceName() throws SQLException {
        prepareFirstDay();
        new EditPlannedPlaceStateHandler(plans).handle("2", session);
        session.setState(DialogState.CHANGE_PLANNED_PLACE_NAME);
        DialogResponse response = new ChangePlannedPlaceNameHandler(plans).handle("Галерея", session);
        String updated = firstDay.replace("Музей, Кремль", "Галерея, Кремль");
        Assertions.assertEquals("Название места успешно изменено\n\n" + updated, response.getAnswer());
        Assertions.assertEquals(DialogState.VIEW_TRIP_PLAN, session.getState());
        Assertions.assertEquals(updated, page("day:2028:1:10").getAnswer());
    }

    /**
     * Новый адрес музея отображается в плане рядом с прежним названием
     */
    @Test
    void testChangePlaceAddress() throws SQLException {
        prepareFirstDay();
        new EditPlannedPlaceStateHandler(plans).handle("2", session);
        session.setState(DialogState.CHANGE_PLANNED_PLACE_ADDRESS);
        DialogResponse response = new ChangePlannedPlaceAddressHandler(plans).handle("Площадь", session);
        String updated = firstDay.replace("Музей, Кремль", "Музей, Площадь");
        Assertions.assertEquals("Адрес места успешно изменен\n\n" + updated, response.getAnswer());
        Assertions.assertEquals(DialogState.VIEW_TRIP_PLAN, session.getState());
        Assertions.assertEquals(updated, page("day:2028:1:10").getAnswer());
    }

    /**
     * Удаление по номеру музея оставляет на странице только кафе
     */
    @Test
    void testDeletePlaceByNumber() throws SQLException {
        prepareFirstDay();
        session.setState(DialogState.DELETE_PLANNED_PLACE);
        DialogResponse response = new DeletePlannedPlaceStateHandler(plans).handle("2", session);
        String remaining = "📆 День 10.1\n\n🍲 Места, где можно поесть:\n" + indent + "1) Ива, Садовая";
        Assertions.assertEquals("☑️ Место успешно удалено из плана\n\n" + remaining, response.getAnswer());
        Assertions.assertEquals(DialogState.VIEW_TRIP_PLAN, session.getState());
        Assertions.assertEquals(remaining, page("day:2028:1:10").getAnswer());
    }

    /**
     * При удалении по неверному номеру бот оставляет план без изменений
     */
    @Test
    void testDeleteUnknownPlace() throws SQLException {
        prepareFirstDay();
        session.setState(DialogState.DELETE_PLANNED_PLACE);
        DialogResponse response = new DeletePlannedPlaceStateHandler(plans).handle("3", session);
        Assertions.assertEquals("Введите номер места, который соответствует номерам из плана на день", response.getAnswer());
        Assertions.assertEquals(DialogState.DELETE_PLANNED_PLACE, session.getState());
        Assertions.assertEquals(firstDay, page("day:2028:1:10").getAnswer());
    }

    /**
     * После удаления поездки пользователь видит обновлённый список городов
     */
    @Test
    void testDeletePlan() throws SQLException {
        session.setTripPlan(plans.createPlan(session.getChatId(), "Казань", first, first.plusDays(1)));
        plans.createPlan(session.getChatId(), "Москва", first, first);
        session.setState(DialogState.DELETE_TRIP_PLAN);
        DialogResponse response = new DeleteTripPlanStateHandler(plans, cityServer).handle("Казань", session);
        String list = "🏖️ Вы составили планы для городов:\n\n" + "\t".repeat(5)
                + "Москва\n\n⚖️ Напишите название города, план которого хотите посмотреть";
        Assertions.assertEquals("🚮 План для города Казань удален\n\n" + list, response.getAnswer());
        Assertions.assertEquals(DialogState.SELECT_CITY_FOR_VIEW_TRIP_PLAN, session.getState());
        Assertions.assertEquals(list, new CreatedTripPlanHandler(plans).execute(session).getAnswer());
    }
}
