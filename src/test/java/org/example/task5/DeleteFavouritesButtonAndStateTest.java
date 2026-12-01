package org.example.task5;

import org.example.command.city.City;
import org.example.command.city.CityProvider;
import org.example.handler.command.favourites.AddFavouritesHandler;
import org.example.handler.command.favourites.DeleteFavouritesHandler;
import org.example.handler.command.favourites.FavouritesHandler;
import org.example.handler.states.favourites.AddFavouritesStateHandler;
import org.example.handler.states.favourites.DeleteFavouriteStateHandler;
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
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Collection;
import java.util.List;

/**
 * Тестирование: обработчика кнопки [удалить] и
 * состояния удаления из избранного
 */
public class DeleteFavouritesButtonAndStateTest {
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
     * Обработчик кнопки [удалить] в избранном
     */
    private final DeleteFavouritesHandler deleteFavouritesHandler = new DeleteFavouritesHandler();

    /**
     * Обработчик состояния удаления места из избранного
     */
    private final DeleteFavouriteStateHandler deleteFavouriteStateHandler =
            new DeleteFavouriteStateHandler(favouritesService);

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
     * У пользователя есть непустое избранное.
     * Избранное города Екатеринбург: 3 места в категории еда и 1 место в категории развлечения
     * Избранное города Москва: 2 места в категории еда
     */
    private void userFavourites() {
        session.setCity("Екатеринбург");
        session.setCategory("food");
        session.setTag("tag:bakeries");
        session.setState(DialogState.IN_TAG_FOOD);
        addFavouritesHandler.execute(session);
        addFavouritesStateHandler.handle("1", session);

        session.setState(DialogState.IN_TAG_FOOD);
        addFavouritesHandler.execute(session);
        addFavouritesStateHandler.handle("3", session);

        session.setState(DialogState.IN_TAG_FOOD);
        addFavouritesHandler.execute(session);
        addFavouritesStateHandler.handle("4", session);

        session.setCity("Екатеринбург");
        session.setState(DialogState.IN_TAG_ATTRACTIONS);
        session.setCategory("attractions");
        session.setTag("tag:shopping");

        addFavouritesHandler.execute(session);
        addFavouritesStateHandler.handle("1", session);

        session.setCity("Москва");
        session.setState(DialogState.IN_TAG_FOOD);
        session.setCategory("food");
        session.setTag("tag:bakeries");

        addFavouritesHandler.execute(session);
        addFavouritesStateHandler.handle("2", session);

        //снова в теге пекарни города москва
        session.setState(DialogState.IN_TAG_FOOD);
        addFavouritesHandler.execute(session);
        addFavouritesStateHandler.handle("3", session);
    }

    /**
     * Пользователь не может удалить место из избранного,
     * если не выбрал город и категорию в избранном
     */
    @Test
    void testUserNotInFavourites() {
        DialogResponse response = deleteFavouritesHandler.execute(session);

        Assertions.assertEquals("Чтобы удалить место из избранного, " +
                "нужно выбрать город и категорию", response.getAnswer());
        //в сессии пользователя состояние ожидания города, поэтому кнопок нет
        Assertions.assertFalse(response.hasButtons());
        //состояния пользователя не изменилось
        Assertions.assertEquals(DialogState.WAITING_FOR_CITY, session.getState());
    }

    /**
     * Если пользователь в избранном выбрал город и категории,
     * то он может удалить место
     */
    @Test
    void testUserInFavouritesCityAndCategory() {
        //избранное пользователя
        userFavourites();
        //просмотр избранного
        favouritesHandler.execute(session);
        //переход в избранном в город и категорию
        favouritesStateHandler.handle("Москва", session);
        favouritesStateHandler.handle("fav:cat:food", session);

        DialogResponse response = deleteFavouritesHandler.execute(session);

        Assertions.assertEquals("Напишите номер места, которое хотите удалить",
                response.getAnswer());
        Assertions.assertEquals(List.of("cat:back"), callbacks(response));
        //переход в состояния удаления из избранного
        Assertions.assertEquals(DialogState.DELETE_IN_FAVOURITES, session.getState());
    }

    /**
     * Ввел некорректный номер места в избранном
     */
    @ParameterizedTest
    @ValueSource(strings = {"0", "4", "-1", "5"})
    void testWrongInputNumber(String input) {
        //избранное пользователя
        userFavourites();
        //просмотр избранного
        favouritesHandler.execute(session);
        //переход в избранном в город и категорию
        favouritesStateHandler.handle("Екатеринбург", session);
        favouritesStateHandler.handle("fav:cat:food", session);
        //пользователь нажал [удалить]
        deleteFavouritesHandler.execute(session);

        DialogResponse response = deleteFavouriteStateHandler.handle(input, session);

        Assertions.assertEquals("В избранном нет места с таким номером",
                response.getAnswer());
        Assertions.assertEquals(List.of("cat:back"), callbacks(response));
        //состояние при этом не меняется
        Assertions.assertEquals(DialogState.DELETE_IN_FAVOURITES, session.getState());
    }

    /**
     * Пользователь ввел некорректное сообщение
     */
    @ParameterizedTest
    @ValueSource(strings = {"первое", "еда", "удалить", "привет", "назад"})
    void testWrongInput(String input) {
        //избранное пользователя
        userFavourites();
        //просмотр избранного
        favouritesHandler.execute(session);
        //переход в избранном в город и категорию
        favouritesStateHandler.handle("Екатеринбург", session);
        favouritesStateHandler.handle("fav:cat:food", session);
        //пользователь нажал [удалить]
        deleteFavouritesHandler.execute(session);

        DialogResponse response = deleteFavouriteStateHandler.handle(input, session);

        Assertions.assertEquals("Чтобы удалить место, нужно ввести его номер",
                response.getAnswer());
        Assertions.assertEquals(List.of("cat:back"), callbacks(response));
        //состояние при этом не меняется
        Assertions.assertEquals(DialogState.DELETE_IN_FAVOURITES, session.getState());
    }

    /**
     * После ввода некорректного номера или значения,
     * ввод следующего корректного номера обработается
     */
    @Test
    void testInputAfterWrongInput() {
        //избранное пользователя
        userFavourites();
        //просмотр избранного
        favouritesHandler.execute(session);
        //переход в избранном в город и категорию
        favouritesStateHandler.handle("Москва", session);
        favouritesStateHandler.handle("fav:cat:food", session);
        //пользователь нажал [удалить]
        deleteFavouritesHandler.execute(session);
        //ввела некорректное значение
        deleteFavouriteStateHandler.handle("3", session);

        DialogResponse response = deleteFavouriteStateHandler.handle("2", session);

        Assertions.assertEquals("""
                Место успешно удалено из избранного
                
                🥗  Еда · Москва
                
                1.📍Дом Хлеба, ул. Тургенева, 4""", response.getAnswer());
        //кнопка удалить место доступна, так из категории было удалено одно из двух мест
        Assertions.assertEquals(List.of("com:delete_favourites", "cat:back"), callbacks(response));
        //при этом вернулись в состояние избранного
        Assertions.assertEquals(DialogState.FAVOURITES, session.getState());

    }

    /**
     * Удалил первое место
     */
    @Test
    void testDeleteFirstPlace() {
        //избранное пользователя
        userFavourites();
        //просмотр избранного
        favouritesHandler.execute(session);
        //переход в избранном в город и категорию
        favouritesStateHandler.handle("Екатеринбург", session);
        favouritesStateHandler.handle("fav:cat:food", session);
        //пользователь нажал [удалить]
        deleteFavouritesHandler.execute(session);

        DialogResponse response = deleteFavouriteStateHandler.handle("1", session);

        Assertions.assertEquals("""
                        Место успешно удалено из избранного
                        
                        🥗  Еда · Екатеринбург
                        
                        1.📍Поль Бейкери, ул. Ленина, 5
                        
                        2.📍Добрый пекарь, ул. Московская, 6""",
                response.getAnswer());
        Assertions.assertEquals(List.of("com:delete_favourites", "cat:back"), callbacks(response));
        //при этом вернулись в состояние просмотра избранного
        Assertions.assertEquals(DialogState.FAVOURITES, session.getState());
    }

    /**
     * Удалили место из середины избранного
     */
    @Test
    void testDeleteMiddlePlace() {
        //избранное пользователя
        userFavourites();
        //просмотр избранного
        favouritesHandler.execute(session);
        //переход в избранном в город и категорию
        favouritesStateHandler.handle("Екатеринбург", session);
        favouritesStateHandler.handle("fav:cat:food", session);
        //пользователь нажал [удалить]
        deleteFavouritesHandler.execute(session);

        DialogResponse response = deleteFavouriteStateHandler.handle("2", session);

        Assertions.assertEquals("""
                        Место успешно удалено из избранного
                        
                        🥗  Еда · Екатеринбург
                        
                        1.📍Французский пекарь, ул. Ленина, 1
                        
                        2.📍Добрый пекарь, ул. Московская, 6""",
                response.getAnswer());
        Assertions.assertEquals(List.of("com:delete_favourites", "cat:back"), callbacks(response));
        //при этом вернулись в состояние просмотра избранного
        Assertions.assertEquals(DialogState.FAVOURITES, session.getState());
    }

    /**
     * Удалил последнее место
     */
    @Test
    void testDeleteLastPlace() {
        //избранное пользователя
        userFavourites();
        //просмотр избранного
        favouritesHandler.execute(session);
        //переход в избранном в город и категорию
        favouritesStateHandler.handle("Екатеринбург", session);
        favouritesStateHandler.handle("fav:cat:food", session);
        //пользователь нажал [удалить]
        deleteFavouritesHandler.execute(session);

        DialogResponse response = deleteFavouriteStateHandler.handle("3", session);

        Assertions.assertEquals("""
                        Место успешно удалено из избранного
                        
                        🥗  Еда · Екатеринбург
                        
                        1.📍Французский пекарь, ул. Ленина, 1
                        
                        2.📍Поль Бейкери, ул. Ленина, 5""",
                response.getAnswer());
        Assertions.assertEquals(List.of("com:delete_favourites", "cat:back"), callbacks(response));
        //при этом вернулись в состояние просмотра избранного
        Assertions.assertEquals(DialogState.FAVOURITES, session.getState());
    }

    /**
     * При удалении всех мест из одной категории.
     * Останется избранное по этому городу,
     * если в других категориях что-то хранится
     */
    @Test
    void testDeleteAllPlacesFromCategoryButNotFromCity() {
        //избранное пользователя
        userFavourites();
        //просмотр избранного
        favouritesHandler.execute(session);
        //переход в избранном в город и категорию
        favouritesStateHandler.handle("Екатеринбург", session);
        favouritesStateHandler.handle("fav:cat:attractions", session);
        //пользователь нажал [удалить]
        deleteFavouritesHandler.execute(session);

        //обработка случая,
        // когда было удалено последнее место в избранном из категории
        DialogResponse response = deleteFavouriteStateHandler.handle("1", session);

        Assertions.assertEquals("По данной категории больше нет избранного",
                response.getAnswer());
        Assertions.assertEquals(List.of("cat:back"), callbacks(response));
        Assertions.assertEquals(DialogState.FAVOURITES, session.getState());

        //пользователь снова перешел в избранное
        DialogResponse favResponse = favouritesHandler.execute(session);

        Assertions.assertEquals("""
                Напишите название города, в избранное которого хотите перейти
                
                1. ⭐ Екатеринбург:		🥗 3 ·  🕌 0 · 🎡 0
                
                2. ⭐ Москва:		🥗 2 ·  🕌 0 · 🎡 0""", favResponse.getAnswer());
        Assertions.assertEquals(List.of("cat:back"), callbacks(response));
        Assertions.assertEquals(DialogState.FAVOURITES, session.getState());
    }

    /**
     * При удалении всех мест из всех категорий по городу удаляется и сам город
     */
    @Test
    void testWithDeleteLastCategoryDeletesCity() {
        //избранное пользователя
        userFavourites();

        //просмотр избранного
        favouritesHandler.execute(session);
        //переход в избранном в город и категорию
        favouritesStateHandler.handle("Москва", session);
        favouritesStateHandler.handle("fav:cat:food", session);

        //пользователь нажал [удалить]
        deleteFavouritesHandler.execute(session);
        //пользователь удалил 1 место
        deleteFavouriteStateHandler.handle("1", session);

        //снова перешел в удаление места
        deleteFavouritesHandler.execute(session);
        //удаляет первое место,
        // так как нумерация после удаления предыдущего места сместилась
        deleteFavouriteStateHandler.handle("1", session);

        //перешел в избранное
        DialogResponse response = favouritesHandler.execute(session);

        Assertions.assertEquals("""
                Напишите название города, в избранное которого хотите перейти
                
                1. ⭐ Екатеринбург:		🥗 3 ·  🕌 0 · 🎡 1""", response.getAnswer());
        Assertions.assertEquals(List.of("cat:back"), callbacks(response));
        Assertions.assertEquals(DialogState.FAVOURITES, session.getState());
    }
}
