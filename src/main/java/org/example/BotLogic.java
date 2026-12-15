package org.example;


import org.example.command.weather.WeatherProvider;
import org.example.handler.ButtonHandler;
import org.example.handler.StateHandler;
import org.example.handler.StateService;
import org.example.handler.command.*;
import org.example.handler.command.categoryByPlaces.AttractionsHandler;
import org.example.handler.command.categoryByPlaces.CultureHandler;
import org.example.handler.command.categoryByPlaces.FoodHandler;
import org.example.handler.command.crudPlaces.AddPlaceHandler;
import org.example.handler.command.crudPlaces.DeletePlaceHandler;
import org.example.handler.command.crudPlaces.EditPlaceHandler;
import org.example.handler.command.favourites.AddFavouritesHandler;
import org.example.handler.command.favourites.DeleteFavouritesHandler;
import org.example.handler.command.favourites.FavouritesHandler;
import org.example.handler.command.tripPlan.*;
import org.example.handler.command.tripPlan.addPlannedPlace.CreatePlannedPlaceHandler;
import org.example.handler.command.tripPlan.addPlannedPlace.FromTagStateHandler;
import org.example.handler.command.tripPlan.addPlannedPlace.SelectPlace.AddSelectPlannedPlaceHandler;
import org.example.handler.command.tripPlan.addPlannedPlace.SelectPlace.SelectPlannedPlaceHandler;
import org.example.handler.command.tripPlan.edit.ChangePlannedPlaceAddress;
import org.example.handler.command.tripPlan.edit.ChangePlannedPlaceName;
import org.example.handler.states.TagHandler;
import org.example.handler.states.WaitingCityHandler;
import org.example.handler.states.WeatherDatesHandler;
import org.example.handler.states.crudPlaces.AddPlaceStateHandler;
import org.example.handler.states.crudPlaces.DeletePlaceStateHandler;
import org.example.handler.states.crudPlaces.EditPlaceStateHandler;
import org.example.handler.states.favourites.AddFavouritesStateHandler;
import org.example.handler.states.favourites.DeleteFavouriteStateHandler;
import org.example.handler.states.favourites.FavouritesStateHandler;
import org.example.handler.states.tripPlan.ChooseDayHandler;
import org.example.handler.states.tripPlan.TripPlanCityHandler;
import org.example.handler.states.tripPlan.TripPlanDatesHandler;
import org.example.handler.states.tripPlan.addPlannedPlace.OwnPlaceHandler;
import org.example.handler.states.tripPlan.addPlannedPlace.SelectPlaceHandler;
import org.example.handler.states.tripPlan.addPlannedPlace.fromTag.InTagStateHandler;
import org.example.handler.states.tripPlan.addPlannedPlace.fromTag.SelectDateHandler;
import org.example.handler.states.tripPlan.delete.DeleteTripPlanStateHandler;
import org.example.handler.states.tripPlan.delete.plannedPlace.DeletePlannedPlaceStateHandler;
import org.example.handler.states.tripPlan.edit.EditPlannedPlaceStateHandler;
import org.example.handler.states.tripPlan.edit.change.ChangePlannedPlaceAddressHandler;
import org.example.handler.states.tripPlan.edit.change.ChangePlannedPlaceNameHandler;
import org.example.handler.states.tripPlan.selectHandlers.CategoryForPlanHandler;
import org.example.handler.states.tripPlan.selectHandlers.SelectPlaceFromTagHandler;
import org.example.handler.states.tripPlan.view.PagingDayHandler;
import org.example.handler.states.tripPlan.view.SelectCityHandler;
import org.example.response.DialogResponse;
import org.example.server.CityServer;
import org.example.server.FavouritesService;
import org.example.server.TripPlanService;
import org.example.server.TripServer;
import org.example.session.BotSession;
import org.example.session.DialogState;
import org.example.session.SessionStorage;

import java.util.HashMap;
import java.util.Map;

/**
 * Логика работы бота, которая не зависит от API
 */
public class BotLogic {
    /**
     * Хранилище сессий пользователей
     */
    private final SessionStorage sessionStorage = new SessionStorage();

    /**
     * Обработчики команд и кнопок: ключ - текст команды или callbackData кнопки
     */
    private final Map<String, ButtonHandler> buttonHandlers;

    /**
     * Обработчик обычного текста в зависимости от состояния диалога
     */
    private final StateService stateService;


    /**
     * Конструктор логики бота, создаёт все обработчики один раз
     * @param cityServer доступ к каталогу городов
     * @param tripServer доступ к каталогам категорий: food, culture, attractions
     * @param weatherProvider источник прогноза погоды
     */
    public BotLogic(CityServer cityServer, TripServer tripServer, FavouritesService favouritesService,
                    TripPlanService tripPlanService, WeatherProvider weatherProvider) {
        TagHandler tagHandler = new TagHandler(tripServer);

        Map<String, ButtonHandler> buttonHandlers = new HashMap<>();
        Map<DialogState, StateHandler> stateHandlers = new HashMap<>();

        buttonHandlers.put("/start", new StartHandler());
        buttonHandlers.put("/help", new HelpHandler());
        buttonHandlers.put("/about_city", new AboutCityHandler(cityServer));
        buttonHandlers.put("/weather", new WeatherHandler());
        buttonHandlers.put("/food", new FoodHandler());
        buttonHandlers.put("/culture", new CultureHandler());
        buttonHandlers.put("/attractions", new AttractionsHandler());
        buttonHandlers.put("/back", new BackHandler(tripPlanService, tagHandler, cityServer));
        buttonHandlers.put("/favourites", new FavouritesHandler(favouritesService));
        buttonHandlers.put("/plan", new TripPlanHandler(tripPlanService));

        buttonHandlers.put("cat:weather", new WeatherHandler());
        buttonHandlers.put("cat:about_city", new AboutCityHandler(cityServer));
        buttonHandlers.put("cat:food", new FoodHandler());
        buttonHandlers.put("cat:culture", new CultureHandler());
        buttonHandlers.put("cat:attractions", new AttractionsHandler());
        buttonHandlers.put("cat:back", new BackHandler(tripPlanService, tagHandler, cityServer));
        buttonHandlers.put("cat:favourites", new FavouritesHandler(favouritesService));

        buttonHandlers.put("com:add_place", new AddPlaceHandler());
        buttonHandlers.put("com:edit_place", new EditPlaceHandler());
        buttonHandlers.put("com:delete_place", new DeletePlaceHandler());
        buttonHandlers.put("com:add_favourites", new AddFavouritesHandler());

        buttonHandlers.put("com:delete_favourites", new DeleteFavouritesHandler());

        buttonHandlers.put("cat:trip_plan", new TripPlanHandler(tripPlanService));

        buttonHandlers.put("com:create_plan", new CreateTripPlanHandler());
        buttonHandlers.put("com:created_plans", new CreatedTripPlanHandler(tripPlanService));

        buttonHandlers.put("com:create_trip_place", new CreatePlannedPlaceHandler());
        buttonHandlers.put("com:select_trip_place", new SelectPlannedPlaceHandler());

        buttonHandlers.put("com:add_planned_place", new AddSelectPlannedPlaceHandler());
        buttonHandlers.put("com:add_planned_place_in_tag_state",
                new FromTagStateHandler(tripPlanService));

        buttonHandlers.put("com:delete_trip_plan", new DeleteTripPlanHandler());

        buttonHandlers.put("com:change:planned_place_name", new ChangePlannedPlaceName());
        buttonHandlers.put("com:change:planned_place_address", new ChangePlannedPlaceAddress());
        buttonHandlers.put("com:complete_trip_plan", new CompleteTripPlanHandler(tripPlanService));

        this.buttonHandlers = buttonHandlers;

        stateHandlers.put(DialogState.WAITING_FOR_CITY, new WaitingCityHandler(cityServer));
        stateHandlers.put(DialogState.CATEGORY_WEATHER, new WeatherDatesHandler(weatherProvider));

        stateHandlers.put(DialogState.CATEGORY_FOOD, tagHandler);
        stateHandlers.put(DialogState.CATEGORY_CULTURE, tagHandler);
        stateHandlers.put(DialogState.CATEGORY_ATTRACTIONS, tagHandler);

        stateHandlers.put(DialogState.IN_TAG_FOOD, tagHandler);
        stateHandlers.put(DialogState.IN_TAG_CULTURE, tagHandler);
        stateHandlers.put(DialogState.IN_TAG_ATTRACTIONS, tagHandler);

        stateHandlers.put(DialogState.ADD_PLACE, new AddPlaceStateHandler(tripServer));

        stateHandlers.put(DialogState.EDIT_PLACE, new EditPlaceStateHandler(tripServer));
        stateHandlers.put(DialogState.CHANGE_NAME, new EditPlaceStateHandler(tripServer));
        stateHandlers.put(DialogState.CHANGE_ADDRESS, new EditPlaceStateHandler(tripServer));

        stateHandlers.put(DialogState.DELETE_PLACE, new DeletePlaceStateHandler(tripServer));

        stateHandlers.put(DialogState.ADD_IN_FAVOURITES,
                new AddFavouritesStateHandler(favouritesService, tripServer));
        stateHandlers.put(DialogState.FAVOURITES,
                new FavouritesStateHandler(cityServer, favouritesService));
        stateHandlers.put(DialogState.DELETE_IN_FAVOURITES,
                new DeleteFavouriteStateHandler(favouritesService));

        stateHandlers.put(DialogState.WAITING_FOR_TRIP_PLAN_CITY,
                new TripPlanCityHandler(tripPlanService, cityServer));
        stateHandlers.put(DialogState.WAITING_FOR_TRIP_PLAN_DATES,
                new TripPlanDatesHandler(tripPlanService));
        stateHandlers.put(DialogState.CHOOSING_DAY, new ChooseDayHandler());

        stateHandlers.put(DialogState.SELECT_CATEGORY_FOR_PLACES,
                new CategoryForPlanHandler(tripPlanService));
        stateHandlers.put(DialogState.ADD_OWN_PLANNED_PLACE,
                new OwnPlaceHandler(tripPlanService));

        stateHandlers.put(DialogState.SELECT_PLACE_FROM_TAG,
                new SelectPlaceFromTagHandler(tagHandler));
        stateHandlers.put(DialogState.ADD_SELECT_PLANNED_PLACE,
                new SelectPlaceHandler(tripPlanService, tripServer));

        stateHandlers.put(DialogState.SELECT_CITY_FOR_VIEW_TRIP_PLAN,
                new SelectCityHandler(tripPlanService, cityServer));
        stateHandlers.put(DialogState.VIEW_TRIP_PLAN,
                new PagingDayHandler(tripPlanService));

        stateHandlers.put(DialogState.ADD_PLANNED_PLACE_FROM_TAG_STATE,
                new InTagStateHandler(tripServer));
        stateHandlers.put(DialogState.SELECT_DATE_TO_ADD_PLANNED_PLACE_FROM_TAG,
                new SelectDateHandler(tripPlanService, tripServer));

        stateHandlers.put(DialogState.DELETE_TRIP_PLAN,
                new DeleteTripPlanStateHandler(tripPlanService, cityServer));
        stateHandlers.put(DialogState.DELETE_PLANNED_PLACE, new DeletePlannedPlaceStateHandler(tripPlanService));

        stateHandlers.put(DialogState.EDIT_PLANNED_PLACE,
                new EditPlannedPlaceStateHandler(tripPlanService));
        stateHandlers.put(DialogState.CHANGE_PLANNED_PLACE_NAME,
                new ChangePlannedPlaceNameHandler(tripPlanService));
        stateHandlers.put(DialogState.CHANGE_PLANNED_PLACE_ADDRESS,
                new ChangePlannedPlaceAddressHandler(tripPlanService));

        this.stateService = new StateService(stateHandlers);
    }

    /**
     * Метод создан для создания сообщения в ответ пользователю:
     * сначала ищется обработчик команды/кнопки, иначе текст обрабатывается по состоянию диалога
     * @param text текст сообщения, которое отправил пользователь
     * @param chatId идентификатор чата пользователя
     * @return ответ от бота
     */
    public DialogResponse makeMessage(String text, long chatId) {
        BotSession session = sessionStorage.getSession(chatId);

        ButtonHandler button = buttonHandlers.get(text);
        if (button != null) {
            return button.execute(session);
        }
        return stateService.handle(text, session);
    }
}