package org.example.handler.command;

import org.example.command.Back;
import org.example.handler.ButtonHandler;
import org.example.handler.states.TagHandler;
import org.example.response.DialogResponse;
import org.example.server.CityServer;
import org.example.server.TripPlanService;
import org.example.session.BotSession;

/**
 * Кнопка back: передаёт нажатие команде {@link Back}
 */
public class BackHandler implements ButtonHandler {
    /**
     * Команда, которая возвращает пользователя на шаг назад
     */
    private final Back back;

    public BackHandler(TripPlanService tripPlanService,
                       TagHandler tagHandler, CityServer cityServer) {
        back = new Back(tripPlanService, tagHandler, cityServer);
    }

    @Override
    public DialogResponse execute(BotSession session) {
        return back.back(session);
    }
}