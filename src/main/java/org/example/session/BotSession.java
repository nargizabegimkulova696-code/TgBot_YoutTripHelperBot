package org.example.session;


import org.example.storage.places.UserPlace;
import org.example.storage.plans.PlannedPlace;
import org.example.storage.plans.TripPlan;

/**
 * Сессия одного пользователя: хранит текущее состояние и название города
 */
public class BotSession {
    /**
     * Текущее состояние диалога с пользователем
     */
    private DialogState state;

    /**
     * Город, который выбрал пользователь, или null, если город ещё не выбран
     */
    private String city;

    /**
     * Категория, в которой находится пользователь
     * Задействуется для категорий: еда, культура, развлечения
     */
    private String category;

    /**
     * Тег, в котором находится пользователь
     */
    private String tag;

    /**
     * Идентификатор чата пользователя
     */
    private final long chatId;

    /**
     * Место пользователя, которое он добавляет/редактирует/удаляет
     */
    private UserPlace place;

    /**
     * Название города для просмотра и удаления избранного
     */
    private String favouriteCity;

    /**
     * Текущая категория в избранном
     */
    private String favouriteCategory;

    /**
     * Текущий план путешествия
     */
    private TripPlan tripPlan;

    /**
     * Текущее место плана
     */
    private PlannedPlace plannedPlace;

    /**
     * Создание сессии пользователя с заданным идентификатором чата
     */
    public BotSession(long chatId) {
        this.chatId = chatId;
        this.state = DialogState.WAITING_FOR_CITY;
        this.city = null;
        this.category = null;
        this.tag = null;
        this.place = null;
        this.favouriteCity = null;
        this.favouriteCategory = null;
        this.tripPlan = null;
        this.plannedPlace = null;
    }

    /**
     * Возврат текущего состояния диалога.
     */
    public DialogState getState() {
        return state;
    }

    /**
     * Возврат идентификатора чата пользователя.
     */
    public long getChatId() {
        return chatId;
    }

    /**
     * Смена состояния диалога.
     */
    public void setState(DialogState state) {
        this.state = state;
    }

    /**
     * Возврат города, выбранный пользователем.
     */
    public String getCity() {
        return city;
    }

    /**
     * Смена города, выбранного пользователем.
     */
    public void setCity(String city) {
        this.city = city;
    }

    /**
     * Сохраняет выбранный город и открывает меню города
     *
     * @param city название найденного города
     */
    public void selectCity(String city) {
        this.city = city;
        this.state = DialogState.CITY_SELECTED;
    }

    /**
     * Сбрасывает выбранный город и переводит диалог к вводу нового города
     */
    public void requestCity() {
        this.city = null;
        this.state = DialogState.WAITING_FOR_CITY;
    }
    /**
     * Меняем значение категории
     */
    public void setCategory(String category) {
        this.category = category;
    }

    /**
     * Возврат текущей категории
     */
    public String getCategory() {
        return category;
    }

    /**
     * Меняем значение тега
     */
    public void setTag(String tag) {
        this.tag = tag;
    }

    /**
     * Возврат текущего тега
     */
    public String getTag() {
        return tag;
    }

    /**
     * Меняем место на другое, на то, которое пользователь хочет
     * добавить, изменить или удалить
     */
    public void setPlace(UserPlace place) {
        this.place = place;
    }

    /**
     * Возврат места
     */
    public UserPlace getPlace() {
        return place;
    }

    /**
     * Меняем город
     */
    public void setFavouriteCity(String city) {
        favouriteCity = city;
    }

    /**
     * Возврат города в избранном
     */
    public String getFavouriteCity() {
        return favouriteCity;
    }

    /**
     * Возврат текущей категории в избранном
     */
    public String getFavouriteCategory() {
        return favouriteCategory;
    }

    /**
     * Смена текущей категории в избранном
     */
    public void setFavouriteCategory(String favouriteCategory) {
        this.favouriteCategory = favouriteCategory;
    }

    /**
     * Кладем план текущего путешествия
     */
    public void setTripPlan(TripPlan tripPlan) {
        this.tripPlan = tripPlan;
    }

    /**
     * Возврат текущего плана путешествия
     */
    public TripPlan getTripPlan() {
        return tripPlan;
    }

    /**
     * Меняет текущее место для плана на путешествие
     */
    public void setPlannedPlace(PlannedPlace plannedPlace) {
        this.plannedPlace = plannedPlace;
    }

    /**
     * Возврат текущего планируемого места для посещения
     */
    public PlannedPlace getPlannedPlace() {
        return plannedPlace;
    }
}