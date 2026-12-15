package org.example.command;

import org.example.handler.command.tripPlan.CreatedTripPlanHandler;
import org.example.handler.command.tripPlan.TripPlanHandler;
import org.example.handler.states.TagHandler;
import org.example.handler.states.tripPlan.TripPlanCityHandler;
import org.example.handler.states.tripPlan.selectHandlers.CategoryForPlanHandler;
import org.example.handler.states.tripPlan.selectHandlers.SelectPlaceFromTagHandler;
import org.example.handler.states.tripPlan.view.SelectCityHandler;
import org.example.response.DialogResponse;
import org.example.response.GuideText;
import org.example.response.KeyboardFactory;
import org.example.server.CityServer;
import org.example.server.StateService;
import org.example.server.TripPlanService;
import org.example.session.BotSession;
import org.example.session.DialogState;

/**
 * Класс, метод которого создает ответное сообщение при нажатии кнопки back
 */
public class Back {
    /**
     * Меняет состояние сессии на состояние категории, в которой находится пользователь
     * т.е. возврат от состояний ADD_PLACE, EDIT_PLACE, DELETE_PLACE к категории
     */
    private final StateService serviceState = new StateService();
    /**
     * Тексты для взаимодействия бота с пользователем
     */
    private final GuideText guideText = new GuideText();

    /**
     * Сервис планов на путешествия
     * Нужен для корректного возврата на итерацию выше
     */
    private final TripPlanService tripPlanService;

    /**
     * Обработчик тегов, категорий: еда, развлечения, культура.
     * Нужен для возврата пользователя в просмотр мест
     */
    private final TagHandler tagHandler;

    /**
     * Сервис работы с состояниями.
     * Нужен, чтобы перевести пользователя из [в план на путешествия]
     * внутри просмотра мест из тега обратно в просмотр мест
     */
    private final StateService stateService = new StateService();

    /**
     * Сервис поиска города.
     * Нужен чтобы из редактирования плана
     * на путешествия вернутся в его просмотр.
     */
    private final CityServer cityServer;

    /**
     * Создания обработчика команды назад и сервиса
     *
     * @param tripPlanService - сервис планов на путешествия
     */
    public Back(TripPlanService tripPlanService, TagHandler tagHandler, CityServer cityServer) {
        this.tagHandler = tagHandler;
        this.tripPlanService = tripPlanService;
        this.cityServer = cityServer;
    }

    /**
     * Метод создает ответное сообщение пользователю при нажатии кнопки back
     * @param session - по сессии пользователя определяется в какое состояние его нужно вернуть
     * @return DialogResponse ответное сообщение, которое получает пользователь, при возврате на итерацию выше
     */
    public DialogResponse back(BotSession session) {
        KeyboardFactory keyboard = new KeyboardFactory();

        switch (session.getState()) {
            case WAITING_FOR_CITY, CITY_SELECTED -> {
                session.requestCity();
                return new DialogResponse(guideText.welcome());
            }
            case IN_TAG_FOOD -> session.setState(DialogState.CATEGORY_FOOD);
            case IN_TAG_CULTURE -> session.setState(DialogState.CATEGORY_CULTURE);
            case IN_TAG_ATTRACTIONS -> session.setState(DialogState.CATEGORY_ATTRACTIONS);

            case ADD_IN_FAVOURITES, ADD_PLACE, EDIT_PLACE, DELETE_PLACE -> serviceState.changeOnCategoryState(session);

            case WAITING_FOR_TRIP_PLAN_CITY,
                 SELECT_CITY_FOR_VIEW_TRIP_PLAN,
                 CONNECTION_TRIP_PLAN_ERROR,
                 CHOOSING_DAY,
                 SELECT_CATEGORY_FOR_PLACES -> {
                return new TripPlanHandler(tripPlanService).execute(session);
            }

            case WAITING_FOR_TRIP_PLAN_DATES -> {
                return new TripPlanCityHandler(tripPlanService, cityServer)
                        .handle(session.getTripPlan().getCity(), session);
            }

            case ADD_SELECT_PLANNED_PLACE -> {
                return new SelectPlaceFromTagHandler(tagHandler).handle(session.getTag(), session);
            }

            case SELECT_PLACE_FROM_TAG, ADD_OWN_PLANNED_PLACE -> {
                session.setState(DialogState.SELECT_CATEGORY_FOR_PLACES);
                return new CategoryForPlanHandler(tripPlanService).
                        handle("category:" + session.getPlannedPlace().getCategory(), session);
            }

            case ADD_PLANNED_PLACE_FROM_TAG_STATE, SELECT_DATE_TO_ADD_PLANNED_PLACE_FROM_TAG -> {
                stateService.changeOnCategoryState(session);
                return tagHandler.handle(session.getTag(), session);
            }

            case EDIT_PLANNED_PLACE,
                 CHANGE_PLANNED_PLACE_ADDRESS,
                 CHANGE_PLANNED_PLACE_NAME,
                 DELETE_PLANNED_PLACE -> {
                return new SelectCityHandler(tripPlanService, cityServer).
                        handle(session.getTripPlan().getCity(), session);
            }

            case DELETE_TRIP_PLAN, VIEW_TRIP_PLAN -> {
                return new CreatedTripPlanHandler(tripPlanService).execute(session);
            }

            default -> {
                if (session.getCity() == null) {
                    session.requestCity();
                    return new DialogResponse(guideText.welcome());
                }

                session.setState(DialogState.CITY_SELECTED);
                return new DialogResponse(guideText.cityMenu(session.getCity()), keyboard.build(session.getState()));
            }
        }

        return new DialogResponse(
                guideText.tags(session.getCity(), session.getState()),
                keyboard.build(session.getState()));
    }
}
