package org.example.task5;

import org.example.command.city.City;
import org.example.command.city.CityProvider;
import org.example.handler.command.favourites.AddFavouritesHandler;
import org.example.handler.command.favourites.FavouritesHandler;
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

import java.util.Arrays;
import java.util.Collection;
import java.util.List;

/**
 * Тестирование обработчика вызовов: /favourites и [избранное]
 * Тестирование обработчика состояния в избранном
 */
public class FavouriteButtonAndStateTest {
    /**
     * Сессия пользователя
     */
    private final BotSession session = new BotSession(1L);

    /**
     * Фейковая бд избранного
     */
    private final UserFavouriteRepository fakeFavouriteStorage = new FakeFavouriteStorage();

    /**
     * Сервис для работы с фейковой бд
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
     * Обработчик добавления мест в избранное
     * Нужен для теста, когда пользователь хочет добавить место в избранное, а потом посмотреть избранное
     */
    private final AddFavouritesHandler addFavouritesHandler = new AddFavouritesHandler();

    /**
     * Нужен для работы обработчика добавления мест в избранное
     */
    private final TripServer tripServer = new TripServer(new FakePlacesProvider(), new FakeStorage());

    /**
     * Обработчик добавления мест в избранное
     * Нужен для теста, когда пользователь добавил места в избранное и хочет посмотреть избранное
     */
    private final AddFavouritesStateHandler addFavouritesStateHandler =
            new AddFavouritesStateHandler(favouritesService, tripServer);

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
     * Пользователь хранит места в избранном и хочет просмотреть их.
     * Тестирование корректного добавления мест в AddFavouritesButtonAndStateTest
     * В избранном города Екатеринбург хранится по одному месту в категориях: еда и развлечения.
     * В избранном города Москва хранится два места в категории еда.
     */
    private void userHasFavourites() {
        session.setCity("Екатеринбург");
        session.setState(DialogState.IN_TAG_FOOD);
        session.setCategory("food");
        session.setTag("tag:bakeries");

        addFavouritesHandler.execute(session);
        addFavouritesStateHandler.handle("1", session);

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
     * У пользователя нет избранного и он нажимает
     * /favourites в меню, не выбрав город
     */
    @Test
    void testUserHasntFavouritesAndCity() {
        DialogResponse response = favouritesHandler.execute(session);

        Assertions.assertEquals("Чтобы добавить место в избранное, сначала нужно выбрать город. " +
                "Для этого напишите его название", response.getAnswer());
        //клавиатуры из кнопок был не должно
        Assertions.assertFalse(response.hasButtons());
        Assertions.assertEquals(DialogState.WAITING_FOR_CITY, session.getState());
    }

    /**
     * Если у пользователя нет избранного, но выбран город,
     * то бот предлагает ему выбрать одну из категорий: еда, культура, развлечения,
     * чтобы добавить место в избранное
     */
    @Test
    void testUserHasCityAndHasntFavourites() {
        session.setCity("Москва");

        DialogResponse response = favouritesHandler.execute(session);

        Assertions.assertEquals("Чтобы добавить место в избранное, " +
                "нужно перейти в одну из категорий и выбрать тег", response.getAnswer());
        Assertions.assertEquals(List.of("cat:food", "cat:culture", "cat:attractions", "cat:back"),
                callbacks(response));
        Assertions.assertEquals(DialogState.FAVOURITES, session.getState());
    }

    /**
     * У пользователя есть места в избранном,
     * тогда бот покажет ему имеющееся избранное и
     * предложит ему выбрать город, в избранное которого, он хочет перейти.
     */
    @Test
    void testUserHasFavourites() {
        userHasFavourites();

        DialogResponse response = favouritesHandler.execute(session);

        //также протестирован корректный вывод всего избранного пользователя
        Assertions.assertEquals("""
                Напишите название города, в избранное которого хотите перейти
                
                1. ⭐ Екатеринбург:		🥗 1 ·  🕌 0 · 🎡 1
                
                2. ⭐ Москва:		🥗 2 ·  🕌 0 · 🎡 0""", response.getAnswer());
        Assertions.assertEquals(List.of("cat:back"), callbacks(response));
        Assertions.assertEquals(DialogState.FAVOURITES, session.getState());
    }

    /**
     * Бот предложил пользователю перейти в одну из категорий, чтобы добавить место.
     * Пользователь ввел что-то другое, вместо нажатия кнопки.
     * При нажатии одной из кнопок, с названием категории,
     * обработка вызова передается обработчику, соответствующей категории.
     * Переход в категорию корректный, так как обработчики были протестированы в PlacesByCategoryTest.
     */
    @Test
    void testWrongInputInFavourites() {
        session.setCity("Челябинск");
        favouritesHandler.execute(session);

        //введено граничное значение, так как пользователю предоставлен
        // список кнопок с названиями: еда, культура, развлечения
        DialogResponse response = favouritesStateHandler.handle("еда", session);

        Assertions.assertEquals("Чтобы воспользоваться избранным вводите те значения, которые просит бот",
                response.getAnswer());
        Assertions.assertEquals(List.of("cat:back"), callbacks(response));
        Assertions.assertEquals(DialogState.FAVOURITES, session.getState());
    }

    /**
     * Избранное пользователя непусто, тогда после выбора города,
     * бот спрашивает в избранное какой категории пользователь хочет перейти и
     * предлагает список кнопок с названиями категорий, в которые можно перейти.
     * Пользователь вводит как города, которые есть и нет в избранном
     */
    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "Москва | В какое избранное хотите перейти? | fav:cat:food/cat:back | FAVOURITES",
            "Екатеринбург | В какое избранное хотите перейти? | fav:cat:food/fav:cat:attractions/cat:back " +
                    "| FAVOURITES",
            "Казань | Вводите название городов из избранного | cat:back | FAVOURITES",
            "Орск | Вводите название городов из избранного | cat:back | FAVOURITES"
    })
    void testUserChooseCityInFavourites(String city, String expectedAnswer,
                                        String expectedCallBacksButtons, DialogState expectedState) {
        userHasFavourites();
        //пользователь ввел /favourites
        // или нажал кнопку [добавить в избранное]
        favouritesHandler.execute(session);
        List<String> expectedButtons = Arrays.asList(expectedCallBacksButtons.split("/"));

        DialogResponse response = favouritesStateHandler.handle(city, session);

        Assertions.assertEquals(expectedAnswer, response.getAnswer());
        Assertions.assertEquals(expectedButtons, callbacks(response));
        Assertions.assertEquals(expectedState, session.getState());
    }

    /**
     * Избранное пользователя непусто.
     * Пользователь выбрал город и категорию.
     * Тестируемые случаи: переход в избранное категории,
     * переход в избранном городе в избранное разных категорий,
     * пользователь, вместо нажатия кнопки, пользователь ввел что-то
     */
    @ParameterizedTest
    @CsvSource(delimiter = ';', value = {
            "Москва; fav:cat:food; '\uD83E\uDD57  Еда · Москва\n" +
                    "\n" +
                    "1.\uD83D\uDCCDДом Хлеба, ул. Тургенева, 4\n" +
                    "\n" +
                    "2.\uD83D\uDCCDПоль Бейкери, ул. Ленина, 5'; com:delete_favourites|cat:back; FAVOURITES",

            "Москва; пекарни; Чтобы воспользоваться избранным вводите те значения, которые просит бот; cat:back; FAVOURITES",

            "Москва; еда; Чтобы воспользоваться избранным вводите те значения, которые просит бот; cat:back; FAVOURITES",

            "Екатеринбург; fav:cat:food; '\uD83E\uDD57  Еда · Екатеринбург\n" +
                    "\n" +
                    "1.\uD83D\uDCCDФранцузский пекарь, ул. Ленина, 1'; com:delete_favourites|cat:back; FAVOURITES",

            "Екатеринбург; fav:cat:attractions; '\uD83C\uDFA1  Развлечения · Екатеринбург\n" +
                    "\n" +
                    "1.\uD83D\uDCCDПассаж, улица Вайнера, 9'; com:delete_favourites|cat:back; FAVOURITES"
    })
    void testUserChooseCategoryInFavourites(String city, String input, String expectedAnswer,
                                            String expectedCallbacks, DialogState expectedState) {
        userHasFavourites();
        favouritesHandler.execute(session);
        favouritesStateHandler.handle(city, session);
        List<String> expectedButtons = Arrays.asList(expectedCallbacks.split("\\|"));

        DialogResponse response = favouritesStateHandler.handle(input, session);

        Assertions.assertEquals(expectedAnswer, response.getAnswer());
        Assertions.assertEquals(expectedButtons, callbacks(response));
        Assertions.assertEquals(expectedState, session.getState());
    }

    /**
     * Переход в избранное из категории "о городе"
     */
    @Test
    void testTransitionFromAboutCityToFavourites() {
        userHasFavourites();
        //пользователь находится в категории "о городе" города Москва
        session.setCity("Москва");
        session.setState(DialogState.CATEGORY_ABOUT_CITY);

        //пользователь нажал кнопку [избранное]
        DialogResponse response = favouritesHandler.execute(session);

        Assertions.assertEquals("""
                Напишите название города, в избранное которого хотите перейти
                
                1. ⭐ Екатеринбург:		🥗 1 ·  🕌 0 · 🎡 1
                
                2. ⭐ Москва:		🥗 2 ·  🕌 0 · 🎡 0""", response.getAnswer());
        Assertions.assertEquals(List.of("cat:back"), callbacks(response));
        Assertions.assertEquals(DialogState.FAVOURITES, session.getState());
    }

    /**
     * Переход в избранное из категории "погода"
     */
    @Test
    void testTransitionFromWeatherToFavourites() {
        userHasFavourites();
        //пользователь находится в категории "погода" города Челябинск
        session.setCity("Челябинск");
        session.setState(DialogState.CATEGORY_WEATHER);

        //пользователь нажал кнопку [избранное]
        DialogResponse response = favouritesHandler.execute(session);

        Assertions.assertEquals("""
                Напишите название города, в избранное которого хотите перейти
                
                1. ⭐ Екатеринбург:		🥗 1 ·  🕌 0 · 🎡 1
                
                2. ⭐ Москва:		🥗 2 ·  🕌 0 · 🎡 0""", response.getAnswer());
        Assertions.assertEquals(List.of("cat:back"), callbacks(response));
        Assertions.assertEquals(DialogState.FAVOURITES, session.getState());
    }


    /**
     * Переход в избранное при вызове /favourites
     * в любой момент диалога с ботом
     */
    @Test
    void testTransitionToFavouritesOne() {
        userHasFavourites();
        //пользователь находится в одном из тегов категории "еда" города Казань
        session.setCity("Казань");
        session.setCategory("food");
        session.setTag("tag:cafe");
        session.setState(DialogState.IN_TAG_FOOD);

        //пользователь вызвал /favourites
        DialogResponse response = favouritesHandler.execute(session);

        Assertions.assertEquals("""
                Напишите название города, в избранное которого хотите перейти
                
                1. ⭐ Екатеринбург:		🥗 1 ·  🕌 0 · 🎡 1
                
                2. ⭐ Москва:		🥗 2 ·  🕌 0 · 🎡 0""", response.getAnswer());
        Assertions.assertEquals(List.of("cat:back"), callbacks(response));
        Assertions.assertEquals(DialogState.FAVOURITES, session.getState());
    }

    /**
     * Переход в избранное при вызове /favourites
     * в любой момент диалога с ботом
     */
    @Test
    void testTransitionToFavouritesTwo() {
        userHasFavourites();
        //пользователь находится в категории культура города Омск
        session.setCity("Омск");
        session.setCategory("culture");
        session.setState(DialogState.CATEGORY_CULTURE);

        //пользователь вызвал /favourites
        DialogResponse response = favouritesHandler.execute(session);

        Assertions.assertEquals("""
                Напишите название города, в избранное которого хотите перейти
                
                1. ⭐ Екатеринбург:		🥗 1 ·  🕌 0 · 🎡 1
                
                2. ⭐ Москва:		🥗 2 ·  🕌 0 · 🎡 0""", response.getAnswer());
        Assertions.assertEquals(List.of("cat:back"), callbacks(response));
        Assertions.assertEquals(DialogState.FAVOURITES, session.getState());
    }
}

