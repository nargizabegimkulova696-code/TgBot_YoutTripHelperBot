package org.example.handler.states;

import org.example.command.places.Place;
import org.example.handler.StateHandler;
import org.example.paging.categoriesByPlaces.Page;
import org.example.paging.categoriesByPlaces.PageCallback;
import org.example.response.DialogResponse;
import org.example.response.KeyboardFactory;
import org.example.server.TripServer;
import org.example.session.BotSession;
import org.example.session.DialogState;

/**
 * Обработчик состояния, в котором находится пользователь
 * после выбора одной из категорий: food, culture, attractions
 */
public class TagHandler implements StateHandler {

    /**
     * Подсказка, если в выбранной подборке пока нет мест
     */
    private static final String EMPTY_TAG =
            "В этой подборке пока нет мест. Вернитесь к тегам и выберите другую.";

    /**
     * Подсказка, если список мест не удалось загрузить
     */
    private static final String PLACES_UNAVAILABLE =
            "Не удалось загрузить места. Вернитесь к тегам и откройте подборку ещё раз.";

    /**
     * Ответное сообщение пользователю из состояний CAT_FOOD и IN_TAG_FOOD
     */
    private static final String FOOD_ANS = "🍲 Места, где можно вкусно покушать:";

    /**
     * Ответное сообщение пользователю из состояний CAT_CULTURE и IN_TAG_CULTURE
     */
    private static final String CULTURE_ANS = "🗽 Места, которые стоит посетить любителям культуры:";

    /**
     * Ответное сообщение пользователю из состояний CAT_ATTRACTIONS и IN_TAG_FOOD
     */
    private static final String ATTRACTIONS_ANS = "🪩 Места для отдыха:";

    /**
     * Ответ, если вместо кнопки прислали текст
     */
    private static final String CHOOSE_TAG = "Выберите, что вас интересует, с помощью кнопок.";

    /**
     * Сервер для получения данных о теге по городу
     */
    private final TripServer server;

    /**
     * Клавиатура кнопок
     */
    private final KeyboardFactory keyboard = new KeyboardFactory();

    /**
     * Инициализация обработчика состояний и сервера
     */
    public TagHandler(TripServer server) {
        this.server = server;
    }

    @Override
    public DialogResponse handle(String text, BotSession session) {
        PageCallback callback;
        try {
            callback = new PageCallback(text);
        } catch (IllegalArgumentException e) {
            return new DialogResponse(CHOOSE_TAG, keyboard.build(session.getState()));
        }

        String title;
        switch (session.getState()) {
            case CATEGORY_FOOD, IN_TAG_FOOD -> {
                session.setState(DialogState.IN_TAG_FOOD);
                session.setTag(callback.getTag());
                title = FOOD_ANS;
            }
            case CATEGORY_CULTURE, IN_TAG_CULTURE -> {
                session.setState(DialogState.IN_TAG_CULTURE);
                session.setTag(callback.getTag());
                title = CULTURE_ANS;
            }
            default -> {
                session.setState(DialogState.IN_TAG_ATTRACTIONS);
                session.setTag(callback.getTag());
                title = ATTRACTIONS_ANS;
            }
        }

        Page<Place> page = server.getPage(session.getChatId(), session.getCity(), callback.getTag(), callback.getPage());
        if (page == null) {
            return new DialogResponse(PLACES_UNAVAILABLE, keyboard.build(session.getState()));
        }

        if (page.isEmpty()) {
            return new DialogResponse(EMPTY_TAG, keyboard.build(session.getState()));
        }

        String answer = title + "\n\n" + server.formatted(page)
                + "\n\nСтраница " + (page.getNumber() + 1) + " из " + page.getTotalPages();

        boolean flag = server.hasUserPlaces(session.getChatId(), session.getCity(), session.getTag());

        return new DialogResponse(answer, keyboard.pageBuild(callback.getTag(), page, flag));
    }
}
