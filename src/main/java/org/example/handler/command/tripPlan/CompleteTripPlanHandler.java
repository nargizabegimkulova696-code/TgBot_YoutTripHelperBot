package org.example.handler.command.tripPlan;

import org.example.handler.ButtonHandler;
import org.example.handler.states.tripPlan.view.PagingDayHandler;
import org.example.paging.tripPlan.DayCallback;
import org.example.response.DialogResponse;
import org.example.server.TripPlanService;
import org.example.session.BotSession;
import org.example.session.DialogState;

/**
 * Обработчик кнопки [завершить составление] в пункте план на путешествие
 */
public class CompleteTripPlanHandler implements ButtonHandler {
    /**
     * Сервис для взаимодействия с бд планов пользователей
     */
    private final TripPlanService service;

    /**
     * Начало ответного сообщение,
     * если пользователь составил план на путешествие
     */
    private static final String FINAL_PLAN = "🏞️ Итоговый план путешествия:\n\n";

    /**
     * Создание обработчика кнопки и сервиса
     *
     * @param service - сервис для взаимодействия с бд планов пользователей
     */
    public CompleteTripPlanHandler(TripPlanService service) {
        this.service = service;
    }

    @Override
    public DialogResponse execute(BotSession session) {
        session.setState(DialogState.VIEW_TRIP_PLAN);
        DayCallback start = new DayCallback(session.getTripPlan().getStartDate());

        DialogResponse response = new PagingDayHandler(service).
                handle(start.createCallback(), session);

        return new DialogResponse(FINAL_PLAN + response.getAnswer(),
                response.getListOfCommands());
    }
}
