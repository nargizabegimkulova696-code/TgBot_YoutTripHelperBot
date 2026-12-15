package org.example.task6;

import org.example.command.places.Place;
import org.example.handler.states.tripPlan.addPlannedPlace.OwnPlaceHandler;
import org.example.handler.states.tripPlan.addPlannedPlace.SelectPlaceHandler;
import org.example.handler.states.tripPlan.addPlannedPlace.fromTag.InTagStateHandler;
import org.example.handler.states.tripPlan.addPlannedPlace.fromTag.SelectDateHandler;
import org.example.handler.states.tripPlan.view.PagingDayHandler;
import org.example.response.Button;
import org.example.response.DialogResponse;
import org.example.server.TripPlanService;
import org.example.server.TripServer;
import org.example.session.BotSession;
import org.example.session.DialogState;
import org.example.storage.plans.PlannedPlace;
import org.example.task4.FakeStorage;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Добавление мест в план вручную и из подборки
 */
public class AddPlannedPlaceTest {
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
     * Отступ перед местом в плане дня
     */
    private final String indent = "\t".repeat(7);

    /**
     * Каталог двух кафе для выбора места
     */
    private final TripServer tripServer = new TripServer((city, tag) -> {
        if ("Казань".equals(city) && "tag:cafe".equals(tag)) {
            return List.of(new Place("Ива", "Садовая"), new Place("Липа", "Полевая"));
        }
        return List.of();
    }, new FakeStorage());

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
     * Выбирает день и категорию для нового места
     */
    private void preparePlaceEntry(DialogState state) throws SQLException {
        session.setTripPlan(plans.createPlan(session.getChatId(), "Казань", first, first.plusDays(1)));
        PlannedPlace place = new PlannedPlace(first.plusDays(1));
        place.setCategory("food");
        session.setPlannedPlace(place);
        session.setState(state);
    }


    /**
     * Ввод своего места
     * сохраняет его на выбранный день
     */
    @Test
    void testAddOwnPlace() throws SQLException {
        preparePlaceEntry(DialogState.ADD_OWN_PLANNED_PLACE);

        DialogResponse response = new OwnPlaceHandler(plans).handle("Ива,Садовая", session);

        Assertions.assertEquals("☑️ Место успешно добавлено в план, выберете следующий пункт:",
                response.getAnswer());
        Assertions.assertEquals(DialogState.SELECT_CATEGORY_FOR_PLACES, session.getState());
        Assertions.assertEquals(List.of("category:food", "category:culture", "category:attractions",
                "com:done|day:2028:1:11", "cat:back"), buttons(response));
        Assertions.assertEquals("📆 День 11.1\n\n🍲 Места, где можно поесть:\n" + indent + "1) Ива, Садовая",
                page("day:2028:1:11").getAnswer());
    }

    /**
     * При вводе без адреса бот предлагает исправить место
     */
    @Test
    void testOwnPlaceWithoutAddress() throws SQLException {
        preparePlaceEntry(DialogState.ADD_OWN_PLANNED_PLACE);

        DialogResponse response = new OwnPlaceHandler(plans).handle("Ива", session);

        Assertions.assertEquals("🖊️ Введите название места в формате: Название, Адрес", response.getAnswer());
        Assertions.assertEquals(DialogState.ADD_OWN_PLANNED_PLACE, session.getState());
        Assertions.assertEquals("📆 День 11.1\n\nПлан на день отсутствует", page("day:2028:1:11").getAnswer());
    }

    /**
     * По номеру из подборки в план добавляется второе кафе
     */
    @Test
    void testSelectCafeByNumber() throws SQLException {
        preparePlaceEntry(DialogState.ADD_SELECT_PLANNED_PLACE);
        session.setTag("tag:cafe");

        DialogResponse response = new SelectPlaceHandler(plans, tripServer).handle("2", session);

        Assertions.assertEquals("☑️ Место успешно добавлено в план, выберете следующий пункт:",
                response.getAnswer());
        Assertions.assertEquals(DialogState.SELECT_CATEGORY_FOR_PLACES, session.getState());
        Assertions.assertEquals("📆 День 11.1\n\n🍲 Места, где можно поесть:\n" + indent + "1) Липа, Полевая",
                page("day:2028:1:11").getAnswer());
    }

    /**
     * После выбора даты, кафе появляется в плане, и бот снова открывает тег
     */
    @Test
    void testAddFromTagOnChosenDay() throws SQLException {
        session.setTripPlan(plans.createPlan(session.getChatId(), "Казань", first, first.plusDays(1)));
        // подборка кафе Казани в сессии
        session.setCity("Казань");
        session.setCategory("food");
        session.setTag("tag:cafe");
        session.setState(DialogState.IN_TAG_FOOD);

        session.setState(DialogState.ADD_PLANNED_PLACE_FROM_TAG_STATE);
        new InTagStateHandler(tripServer).handle("2", session);

        Assertions.assertEquals(DialogState.SELECT_DATE_TO_ADD_PLANNED_PLACE_FROM_TAG, session.getState());

        DialogResponse response = new SelectDateHandler(plans, tripServer).handle("day:2028:1:11", session);

        Assertions.assertEquals("☑️ Липа добавлено в план 📆 на день 11.1\nв пункт «🍲 Места, где можно поесть»\n\n"
                        + "🍲 Места, где можно вкусно покушать:\n\n1) Ива, Садовая\n\n2) Липа, Полевая\n\nСтраница 1 из 1",
                response.getAnswer());
        Assertions.assertEquals(DialogState.IN_TAG_FOOD, session.getState());
        Assertions.assertEquals("📆 День 11.1\n\n🍲 Места, где можно поесть:\n" + indent + "1) Липа, Полевая",
                page("day:2028:1:11").getAnswer());
        Assertions.assertEquals("📆 День 10.1\n\nПлан на день отсутствует", page("day:2028:1:10").getAnswer());
    }
}
