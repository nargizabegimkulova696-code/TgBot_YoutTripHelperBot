package org.example.task3;

import org.example.handler.ButtonHandler;
import org.example.handler.command.categoryByPlaces.AttractionsHandler;
import org.example.handler.command.categoryByPlaces.CultureHandler;
import org.example.handler.command.categoryByPlaces.FoodHandler;
import org.example.response.Button;
import org.example.response.DialogResponse;
import org.example.session.BotSession;
import org.example.session.DialogState;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * Тестирование логики обработки команд и кнопок: food, culture, attractions
 */
public class PlacesByCategoryTest {
    /**
     * Сессия пользователя
     */
    private final BotSession session = new BotSession(1);

    /**
     * Словарь, содержащий обработчиков команд и кнопок
     */
    private final Map<String, ButtonHandler> handlers = Map.of(
            "cat:food", new FoodHandler(),
            "cat:culture", new CultureHandler(),
            "cat:attractions", new AttractionsHandler(),

            "/food", new FoodHandler(),
            "/culture", new CultureHandler(),
            "/attractions", new AttractionsHandler()
    );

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
     * Тестирование ответного сообщения при выборе категории еда
     */
    @Test
    void TestFoodHandlerButton() {
        session.setCity("Москва");
        session.setState(DialogState.CITY_SELECTED);

        DialogResponse response = handlers.get("cat:food").execute(session);

        Assertions.assertEquals("📍 Москва → Где поесть\n\nГде хотели бы перекусить? Выберите, что поискать.", response.getAnswer());
        Assertions.assertEquals(List.of("tag:restaurants",
                "tag:cafe",
                "tag:bakeries",
                "tag:pizzerias",
                "tag:fastfood",
                "cat:back"), callbacks(response));
        Assertions.assertEquals(DialogState.CATEGORY_FOOD, session.getState());
    }

    /**
     * Тестирование ответного сообщения при выборе категории культура
     */
    @Test
    void TestCultureHandlerButton() {
        session.setCity("Екатеринбург");
        session.setState(DialogState.CITY_SELECTED);

        DialogResponse response = handlers.get("cat:culture").execute(session);

        Assertions.assertEquals("📍 Екатеринбург → Что посмотреть\n\nЧто бы хотели увидеть в городе?", response.getAnswer());
        Assertions.assertEquals(List.of("tag:museums",
                "tag:temples",
                "tag:monuments",
                "tag:theaters",
                "tag:historical_buildings", "cat:back"), callbacks(response));
        Assertions.assertEquals(DialogState.CATEGORY_CULTURE, session.getState());
    }

    /**
     * Тестирование ответного сообщения при выборе категории развлечения
     */
    @Test
    void TestAttractionsHandlerButton() {
        session.setCity("Челябинск");
        session.setState(DialogState.CITY_SELECTED);

        DialogResponse response = handlers.get("cat:attractions").execute(session);

        Assertions.assertEquals("📍 Челябинск → Чем заняться\n\nКак хотели бы провести время?", response.getAnswer());
        Assertions.assertEquals(List.of(
                "tag:shopping",
                "tag:attraction_parks",
                "tag:movie",
                "tag:zoos",
                "tag:nature",
                "cat:back"
        ), callbacks(response));
        Assertions.assertEquals(DialogState.CATEGORY_ATTRACTIONS, session.getState());
    }

    /**
     * Тестирование вызова команд еда, культура, развлечения, находясь в не выбранном городе
     */
    @ParameterizedTest
    @ValueSource(strings = {"/food", "/culture", "/attractions"})
    void TestHandlerCommandWithNullCity(String command) {
        DialogResponse response = handlers.get(command).execute(session);

        Assertions.assertEquals("Сначала выберите город. Для этого напишите его название.", response.getAnswer());
        Assertions.assertEquals(DialogState.WAITING_FOR_CITY, session.getState());
    }

    /**
     * Тестирования вызова команд еда, культура, развлечения, находясь в других категориях или тегах
     *
     * @param city          - текущий город
     * @param state         - состояние, в котором находимся сейчас
     * @param command       - команда, которую вызываем
     * @param expectedState - ожидаемая смена состояния
     * @param expectedAnswer - ожидаемый заголовок и подсказка
     */
    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "Москва | CATEGORY_ABOUT_CITY | /food | CATEGORY_FOOD | 📍 Москва → Где поесть\\n\\nГде хотели бы перекусить? Выберите, что поискать.",
            "Челябинск | CATEGORY_WEATHER | /culture | CATEGORY_CULTURE | 📍 Челябинск → Что посмотреть\\n\\nЧто бы хотели увидеть в городе?",
            "Томск | IN_TAG_FOOD | /attractions | CATEGORY_ATTRACTIONS | 📍 Томск → Чем заняться\\n\\nКак хотели бы провести время?"
    })
    void TestFoodCommandsInDiffsStates(String city, DialogState state, String command,
                                       DialogState expectedState, String expectedAnswer) {
        session.setCity(city);
        session.setState(state);

        DialogResponse response = handlers.get(command).execute(session);

        Assertions.assertEquals(expectedAnswer.replace("\\n", "\n"), response.getAnswer());
        Assertions.assertEquals(expectedState, session.getState());
    }
}
