package org.example.task5;

import org.example.command.city.City;
import org.example.command.city.CityProvider;
import org.example.handler.command.favourites.AddFavouritesHandler;
import org.example.handler.command.favourites.DeleteFavouritesHandler;
import org.example.handler.command.favourites.FavouritesHandler;
import org.example.handler.states.crudPlaces.AddPlaceStateHandler;
import org.example.handler.states.favourites.AddFavouritesStateHandler;
import org.example.handler.states.favourites.FavouritesStateHandler;
import org.example.response.Button;
import org.example.response.DialogResponse;
import org.example.server.CityServer;
import org.example.server.FavouritesService;
import org.example.server.TripServer;
import org.example.session.BotSession;
import org.example.session.DialogState;
import org.example.storage.favourites.UserFavouriteRepository;
import org.example.task4.FakeStorage;
import org.example.task5.fakeProviders.FakeCityProvider;
import org.example.task5.fakeProviders.FakePlacesProvider;
import org.example.task5.storageTest.FakeFavouriteStorage;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Collection;
import java.util.List;

/**
 * Тестирование: обработчика кнопки [добавить в избранное]
 * и состояние добавления в избранное
 */
public class AddFavouritesButtonsAndStateTest {
    /**
     * Сессия пользователя
     */
    private final BotSession session = new BotSession(1L);

    /**
     * Фейковая бд избранного
     */
    private final UserFavouriteRepository fakeFavouriteStorage = new FakeFavouriteStorage();

    /**
     * Сервис для запросов к фейковой бд
     */
    private final FavouritesService favouritesService = new FavouritesService(fakeFavouriteStorage);

    /**
     * Обработчик /favourites и [избранное]
     */
    private final FavouritesHandler favouritesHandler = new FavouritesHandler(favouritesService);

    /**
     * Фейковый провайдер вместо api города
     */
    private final CityProvider cityProvider = new FakeCityProvider();

    /**
     * Сервис городов, нужен для работы обработчика состояния избранного
     */
    private final CityServer cityServer = new CityServer(cityProvider,
            (city) -> {
                return new City("", "", "",
                        "", "", "", "");
            });

    /**
     * Обработчик состояния избранного
     */
    private final FavouritesStateHandler favouritesStateHandler =
            new FavouritesStateHandler(cityServer, favouritesService);

    /**
     * Обработчик нажатия кнопки [добавить в избранное]
     */
    private final AddFavouritesHandler addFavouritesHandler = new AddFavouritesHandler();

    /**
     * Нужен для работы обработчика состояния добавления мест в избранное
     */
    private final TripServer tripServer = new TripServer(new FakePlacesProvider(), new FakeStorage());

    /**
     * Обработчик состояния добавления мест в избранное
     */
    private final AddFavouritesStateHandler addFavouritesStateHandler =
            new AddFavouritesStateHandler(favouritesService, tripServer);

    /**
     * Обработчик состояние добавления места пользователя
     * в общий список мест
     */
    private final AddPlaceStateHandler addPlaceStateHandler = new AddPlaceStateHandler(tripServer);

    /**
     * Обработчик кнопки [удалить] в избранном
     */
    private final DeleteFavouritesHandler deleteFavouritesHandler = new DeleteFavouritesHandler();

    /**
     * Метод возвращает список из callback от кнопок
     *
     * @param response - сообщение, из которого берем список кнопок
     */
    List<String> callbacks(DialogResponse response) {
        return response
                .getListOfCommands()
                .stream()
                .flatMap(Collection::stream)
                .map(Button::getCallBackData)
                .toList();
    }

    /**
     * Кнопка [добавить в избранное] недоступна при просмотре мест в избранном.
     * При просмотре избранного доступно только [удалить][назад]
     */
    @Test
    void testAddButtonNotInReadFavourites() {
        //у пользователя есть избранное
        session.setCity("Екатеринбург");
        session.setState(DialogState.IN_TAG_FOOD);
        session.setCategory("food");
        session.setTag("tag:bakeries");

        addFavouritesHandler.execute(session);
        addFavouritesStateHandler.handle("1", session);

        //пользователь нажал /favourites
        favouritesHandler.execute(session);
        //название города, в который пользователь хочет перейти
        favouritesStateHandler.handle("Екатеринбург", session);

        //название категории, избранное которой пользователь хочет посмотреть
        DialogResponse response = favouritesStateHandler.handle("fav:cat:food", session);

        Assertions.assertEquals(List.of("com:delete_favourites", "cat:back"), callbacks(response));
    }

    /**
     * Пользователь нажал кнопку [добавить в избранное],
     * которая осталось в диалоге выше при просмотре мест в теге,
     * но пользователь перезапускал бота, например
     */
    @Test
    void testErrorAddFavouritesButton() {
        DialogResponse response = addFavouritesHandler.execute(session);

        Assertions.assertEquals("Чтобы добавить место в избранное, нужно перейти в одну " +
                "из категорий: еда, культура, развлечения", response.getAnswer());
        //кнопок нет в состоянии ожидании города
        Assertions.assertFalse(response.hasButtons());
        //состояние при этом не меняется на ADD_IN_FAVOURITES
        Assertions.assertEquals(DialogState.WAITING_FOR_CITY, session.getState());
    }

    /**
     * Пользователь находится в теге одной из категории: еда, развлечения, культура.
     * Пользователь нажал кнопку [добавить в избранное]
     */
    @Test
    void testAddInFavouritesButtonHandler() {
        session.setCity("Томск");
        session.setState(DialogState.IN_TAG_CULTURE);
        session.setCategory("culture");
        session.setTag("tag:monuments");

        DialogResponse response = addFavouritesHandler.execute(session);

        Assertions.assertEquals("Напишите номер места, которое хотите добавить",
                response.getAnswer());
        Assertions.assertEquals(List.of("cat:back"), callbacks(response));
        Assertions.assertEquals(DialogState.ADD_IN_FAVOURITES, session.getState());
    }

    /**
     * Пользователь, при попытке добавить место в избранное,
     * ввел номер места, которого нет в списке
     */
    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "Москва|food|tag:bakeries|IN_TAG_FOOD|5|Чтобы добавить место в избранное, " +
                    "укажите его номер из списка|cat:back|ADD_IN_FAVOURITES",
            "Орск|food|tag:bakeries|IN_TAG_FOOD|0|Чтобы добавить место в избранное, " +
                    "укажите его номер из списка|cat:back|ADD_IN_FAVOURITES",
            "Екатеринбург|attractions|tag:shopping|IN_TAG_ATTRACTIONS|-1|" +
                    "Чтобы добавить место в избранное, укажите его номер из списка|cat:back|ADD_IN_FAVOURITES"
    })
    void testAddWrongNumber(String city, String category, String tag,
                            DialogState state, String inputNumber, String expectedAnswer,
                            String expectedButton, DialogState expectedState) {
        //пользователь выбрал город,
        // категорию и перешел в просмотр мест тега
        session.setCity(city);
        session.setCategory(category);
        session.setTag(tag);
        session.setState(state);

        //пользователь выбрал [добавить в избранное]
        addFavouritesHandler.execute(session);

        DialogResponse response = addFavouritesStateHandler.handle(inputNumber, session);

        Assertions.assertEquals(expectedAnswer, response.getAnswer());
        Assertions.assertEquals(List.of(expectedButton), callbacks(response));
        //состояние диалога перешло в добавление избранного
        Assertions.assertEquals(expectedState, session.getState());
    }

    /**
     * Пользователь вместо номера места,
     * которое хочет добавить, ввел что-то другое
     */
    @ParameterizedTest
    @ValueSource(strings = {"первое", "последнее", "назад", "привет"})
    void testNotNumberInput(String input) {
        //пользователь выбрал город,
        // категорию и перешел в просмотр мест тега
        session.setCity("Ижевск");
        session.setCategory("food");
        session.setTag("tag:bakeries");
        session.setState(DialogState.IN_TAG_FOOD);

        //пользователь выбрал [добавить в избранное]
        addFavouritesHandler.execute(session);

        DialogResponse response = addFavouritesStateHandler.handle(input, session);

        Assertions.assertEquals("Чтобы добавить место в избранное, " +
                "нужно написать его номер", response.getAnswer());
        Assertions.assertEquals(List.of("cat:back"), callbacks(response));
        //состояние диалога перешло в добавление избранного
        Assertions.assertEquals(DialogState.ADD_IN_FAVOURITES, session.getState());
    }

    /**
     * После ввода некорректного номера или значения,
     * ввод следующего корректно обработается
     */
    @Test
    void testRightInputAfterWrong() {
        //пользователь выбрал город,
        // категорию и перешел в просмотр мест тега
        session.setCity("Ижевск");
        session.setCategory("food");
        session.setTag("tag:bakeries");
        session.setState(DialogState.IN_TAG_FOOD);

        //пользователь выбрал [добавить в избранное]
        addFavouritesHandler.execute(session);
        //пользователь ввел некорректное значение
        addFavouritesStateHandler.handle("6", session);

        DialogResponse response = addFavouritesStateHandler.handle("2", session);

        Assertions.assertEquals("Место успешно добавлено в избранное\n\n\uD83E\uDD57  Еда · Ижевск\n\n1.\uD83D\uDCCDДом Хлеба, ул. Тургенева, 4", response.getAnswer());
        Assertions.assertEquals(List.of("com:delete_favourites", "cat:back"), callbacks(response));
        //при этом перешли в состояние просмотр избранного
        Assertions.assertEquals(DialogState.FAVOURITES, session.getState());
    }

    /**
     * Пользователь добавил место в избранное категории еда
     */
    @Test
    void testAddPlaceInCategoryFood() {
        //пользователь выбрал город,
        // категорию и перешел в просмотр мест тега
        session.setCity("Суздаль");
        session.setCategory("food");
        session.setTag("tag:bakeries");
        session.setState(DialogState.IN_TAG_FOOD);

        //пользователь выбрал [добавить в избранное]
        addFavouritesHandler.execute(session);

        DialogResponse response = addFavouritesStateHandler.handle("2", session);

        Assertions.assertEquals("""
                Место успешно добавлено в избранное
                
                🥗  Еда · Суздаль
                
                1.📍Дом Хлеба, ул. Тургенева, 4""", response.getAnswer());
        Assertions.assertEquals(List.of("com:delete_favourites", "cat:back"), callbacks(response));
        //перешли в состояние просмотра избранного
        Assertions.assertEquals(DialogState.FAVOURITES, session.getState());
    }

    /**
     * Пользователь добавил место в избранное категории развлечения
     */
    @Test
    void testAddPlaceInCategoryAttractions() {
        //пользователь выбрал город,
        // категорию и перешел в просмотр мест тега
        session.setCity("Екатеринбург");
        session.setCategory("attractions");
        session.setTag("tag:shopping");
        session.setState(DialogState.IN_TAG_ATTRACTIONS);

        //нажал кнопку [добавить в избранное]
        addFavouritesHandler.execute(session);

        DialogResponse response = addFavouritesStateHandler.handle("3", session);

        Assertions.assertEquals("""
                Место успешно добавлено в избранное
                
                🎡  Развлечения · Екатеринбург
                
                1.📍Гринвич, улица 8 Марта, 46""", response.getAnswer());
        Assertions.assertEquals(List.of("com:delete_favourites", "cat:back"), callbacks(response));
        //перешли в состояние просмотра избранного
        Assertions.assertEquals(DialogState.FAVOURITES, session.getState());
    }

    /**
     * Пользователь добавил место в избранное категории культура
     */
    @Test
    void testAddPlaceInCategoryCulture() {
        //пользователь выбрал город,
        // категорию и перешел в просмотр мест тега
        session.setCity("Казань");
        session.setCategory("culture");
        session.setTag("tag:monuments");
        session.setState(DialogState.IN_TAG_CULTURE);

        //нажал кнопку [добавить в избранное]
        addFavouritesHandler.execute(session);

        DialogResponse response = addFavouritesStateHandler.handle("3", session);

        Assertions.assertEquals("""
                Место успешно добавлено в избранное
                
                🕌  Культура · Казань
                
                1.📍свт. Филипп II Московский, Соборная площадь""", response.getAnswer());
        Assertions.assertEquals(List.of("com:delete_favourites", "cat:back"), callbacks(response));
        //перешли в состояние просмотра избранного
        Assertions.assertEquals(DialogState.FAVOURITES, session.getState());
    }

    /**
     * Пользователь снова добавил место
     * в избранное того же города той же категории
     */
    @Test
    void testAddFavoritePlaceSameCityAndCategory() {
        //пользователь выбрал город,
        // категорию и перешел в просмотр мест тега
        session.setCity("Москва");
        session.setCategory("food");
        session.setTag("tag:bakeries");
        session.setState(DialogState.IN_TAG_FOOD);

        //нажал кнопку [добавить в избранное]
        addFavouritesHandler.execute(session);
        //добавил место
        addFavouritesStateHandler.handle("1", session);

        //вернулся в просмотр мест тега
        session.setState(DialogState.IN_TAG_FOOD);
        //снова нажал кнопку [добавить в избранное]
        addFavouritesHandler.execute(session);

        DialogResponse response = addFavouritesStateHandler.handle("3", session);

        Assertions.assertEquals("""
                Место успешно добавлено в избранное
                
                🥗  Еда · Москва
                
                1.📍Французский пекарь, ул. Ленина, 1
                
                2.📍Поль Бейкери, ул. Ленина, 5""", response.getAnswer());
        Assertions.assertEquals(List.of("com:delete_favourites", "cat:back"), callbacks(response));
        //перешли в состояние просмотра избранного
        Assertions.assertEquals(DialogState.FAVOURITES, session.getState());
    }

    /**
     * Пользователь добавил внутри одного города места в разные категории
     */
    @Test
    void testDifferentCategoriesPlacesAdd() {
        //пользователь выбрал город,
        // категорию и перешел в просмотр мест тега
        session.setCity("Казань");
        session.setCategory("food");
        session.setTag("tag:bakeries");
        session.setState(DialogState.IN_TAG_FOOD);

        //добавление места в избранное
        addFavouritesHandler.execute(session);
        addFavouritesStateHandler.handle("1", session);

        //возврат к просмотру мест тега
        session.setState(DialogState.IN_TAG_FOOD);
        addFavouritesHandler.execute(session);

        //повторное добавление в избранное
        addFavouritesStateHandler.handle("3", session);

        //перешел в другую категорию и выбрал тег
        session.setCategory("attractions");
        session.setTag("tag:shopping");
        session.setState(DialogState.IN_TAG_ATTRACTIONS);

        //добавление места из другого тега другой категории
        addFavouritesHandler.execute(session);
        addFavouritesStateHandler.handle("4", session);

        //пользователь вызвал /favourites
        DialogResponse response = favouritesHandler.execute(session);

        Assertions.assertEquals("""
                Напишите название города, в избранное которого хотите перейти
                
                1. ⭐ Казань:		🥗 2 ·  🕌 0 · 🎡 1""", response.getAnswer());
        Assertions.assertEquals(List.of("cat:back"), callbacks(response));
        //перешли в состояние просмотра избранного
        Assertions.assertEquals(DialogState.FAVOURITES, session.getState());
    }

    /**
     * Пользователь может добавлять места в избранное не только от апи,
     * но и те которые он сам вносил в общий список мест
     */
    @Test
    void testAddUserPlacesInFavourites() {
        //пользователь выбрал город,
        //категорию и перешел в просмотр мест тега
        session.setCity("Москва");
        session.setCategory("food");
        session.setTag("tag:bakeries");
        session.setState(DialogState.IN_TAG_FOOD);

        //добавил место в общий список мест
        addPlaceStateHandler.handle("Булочки, улица Мира - 10", session);
        addPlaceStateHandler.handle("com:save", session);

        //вернулся к просмотру мест и добавил место в избранное
        session.setState(DialogState.IN_TAG_FOOD);
        addFavouritesHandler.execute(session);

        DialogResponse response = addFavouritesStateHandler.handle("5", session);

        Assertions.assertEquals("""
                Место успешно добавлено в избранное
                
                🥗  Еда · Москва
                
                1.📍Булочки, улица Мира - 10""", response.getAnswer());
        Assertions.assertEquals(List.of("com:delete_favourites", "cat:back"), callbacks(response));
        Assertions.assertEquals(DialogState.FAVOURITES, session.getState());
    }

    /**
     * Пользователь хочет добавить место в избранное,
     * которое добавлял ранее
     */
    @Test
    void testAddSamePlaceInFavourite() {
        //пользователь выбрал город,
        // категорию и перешел в просмотр мест тега
        session.setCity("Орск");
        session.setCategory("attractions");
        session.setTag("tag:shopping");
        session.setState(DialogState.IN_TAG_ATTRACTIONS);

        //нажал кнопку [добавить в избранное]
        addFavouritesHandler.execute(session);
        //добавил место
        addFavouritesStateHandler.handle("2", session);

        //вернулся в просмотр мест тега
        session.setState(DialogState.IN_TAG_FOOD);
        //снова нажал кнопку [добавить в избранное]
        addFavouritesHandler.execute(session);

        DialogResponse response = addFavouritesStateHandler.handle("2", session);

        Assertions.assertEquals("Место уже добавлено в избранное", response.getAnswer());
        Assertions.assertEquals(List.of("cat:back"), callbacks(response));
        //остались в состоянии добавления в избранное
        Assertions.assertEquals(DialogState.ADD_IN_FAVOURITES, session.getState());
    }

    /**
     * Пользователь может перейти в удаление
     * только что добавленного места
     */
    @Test
    void testTransitionToDeletePlaceFromAdd() {
        //пользователь выбрал город,
        // категорию и перешел в просмотр мест тега
        session.setCity("Казань");
        session.setCategory("attractions");
        session.setTag("tag:shopping");
        session.setState(DialogState.IN_TAG_ATTRACTIONS);

        //нажал кнопку [добавить в избранное]
        addFavouritesHandler.execute(session);
        //добавил место
        addFavouritesStateHandler.handle("2", session);

        //нажал кнопку удалить
        DialogResponse response = deleteFavouritesHandler.execute(session);

        Assertions.assertEquals("Напишите номер места, которое хотите удалить", response.getAnswer());
        Assertions.assertEquals(List.of("cat:back"), callbacks(response));
        //перешли в состояние удаления места
        Assertions.assertEquals(DialogState.DELETE_IN_FAVOURITES, session.getState());
    }
}
