package org.example.handler.states;

import org.apache.commons.lang3.StringUtils;
import org.example.handler.StateHandler;
import org.example.response.DialogResponse;
import org.example.response.GuideText;
import org.example.response.KeyboardFactory;
import org.example.server.CityServer;
import org.example.server.ServiceState;
import org.example.session.BotSession;

/**
 * Состояние WAITING_FOR_CITY: пользователь вводит название города
 */
public class WaitingCityHandler implements StateHandler {
    /**
     * Тексты для взаимодействия бота с пользователем
     */
    private final GuideText guideText = new GuideText();

    /**
     * Доступ к каталогу городов
     */
    private final CityServer server;

    /**
     * Сервис для смены состояния сессии
     */
    private final ServiceState serviceState = new ServiceState();

    /**
     * Кнопки с категориями
     */
    private final KeyboardFactory keyboard = new KeyboardFactory();

    /**
     * Создание от сервера WaitingCityHandler
     */
    public WaitingCityHandler(CityServer server) {
        this.server = server;
    }

    @Override
    public DialogResponse handle(String text, BotSession session) {
        String city = server.findCityByName(text);
        if (StringUtils.isBlank(city)) {
            return new DialogResponse(guideText.cityNotFound());
        }
        session.selectCity(city);
        return new DialogResponse(guideText.cityMenu(city), keyboard.build(session.getState()));
    }
}