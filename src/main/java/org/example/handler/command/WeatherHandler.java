package org.example.handler.command;

import org.example.handler.ButtonHandler;
import org.example.handler.states.WeatherDatesHandler;
import org.example.response.DialogResponse;
import org.example.response.GuideText;
import org.example.response.KeyboardFactory;
import org.example.session.BotSession;
import org.example.session.DialogState;

/**
 * Кнопка weather: проверяет, что город выбран, переводит в состояние CAT_WEATHER и просит ввести период.
 * Сами даты потом разбирает {@link WeatherDatesHandler}
 */
public class WeatherHandler implements ButtonHandler {
    /**
     * Тексты для взаимодействия бота с пользователем
     */
    private final GuideText guideText = new GuideText();

    /**
     * Просьба ввести период дат
     */
    private static final String ASK_DATES =
            "📍 %s → Погода\n\n"
                    + "На какие даты посмотреть прогноз?\n"
                    + "Напишите период в формате дд.мм - дд.мм. "
                    + "Доступны ближайшие " + WeatherDatesHandler.MAX_DAYS + " дней.";

    /**
     * Кнопки с категориями
     */
    private final KeyboardFactory keyboard = new KeyboardFactory();

    @Override
    public DialogResponse execute(BotSession session) {
        String city = session.getCity();
        if (city == null) {
            return new DialogResponse(guideText.chooseCity());
        }

        session.setState(DialogState.CATEGORY_WEATHER);
        return new DialogResponse(
                ASK_DATES.formatted(city),
                keyboard.build(session.getState()));
    }
}