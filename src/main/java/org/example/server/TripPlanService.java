package org.example.server;

import org.example.command.places.Place;
import org.example.storage.plans.PlannedPlace;
import org.example.storage.plans.TripPlan;
import org.example.storage.plans.TripPlanRepository;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Сервис для работы с планами путешествий
 */
public class TripPlanService {
    /**
     * Хранилище планов путешествий
     */
    private final TripPlanRepository storage;

    /**
     * Заголовок раздела с местами, где можно поесть
     */
    private static final String FOOD = "\n\n🍲 Места, где можно поесть:";

    /**
     * Заголовок раздела с местами для развлечений
     */
    private static final String ATTRACTIONS = "\n🎢 Места, где можно развлечься:";

    /**
     * Заголовок раздела с культурными местами
     */
    private static final String CULTURE = "\n🏛️ Места, где можно окультуриться:";

    /**
     * Создаёт сервис планов путешествий.
     *
     * @param storage хранилище планов путешествий
     */
    public TripPlanService(TripPlanRepository storage) {
        this.storage = storage;
    }

    /**
     * Проверяет, есть ли у пользователя хотя бы один план путешествия.
     *
     * @param chatId идентификатор чата пользователя
     * @return true, если у пользователя есть планы, иначе false
     * @throws SQLException если произошла ошибка при работе с базой данных
     */
    public boolean hasUserPlans(long chatId) throws SQLException {
        return !storage.getPlans(chatId).isEmpty();
    }

    /**
     * Создаёт новый план путешествия для города.
     *
     * @param chatId идентификатор чата пользователя
     * @param city   название города
     * @param start  дата начала путешествия
     * @param end    дата окончания путешествия
     * @return созданный план путешествия
     * @throws SQLException если произошла ошибка при работе с базой данных
     */
    public TripPlan createPlan(long chatId, String city, LocalDate start, LocalDate end) throws SQLException {
        return storage.createPlan(chatId, city, start, end);
    }

    /**
     * Удаляет план путешествия вместе со всеми местами в нём.
     *
     * @param chatId идентификатор чата пользователя
     * @param planId идентификатор плана
     * @return true, если план был удалён, иначе false
     * @throws SQLException если произошла ошибка при работе с базой данных
     */
    public boolean deletePlan(long chatId, long planId) throws SQLException {
        return storage.deletePlan(chatId, planId);
    }

    /**
     * Ищет план путешествия пользователя для указанного города.
     *
     * @param chatId идентификатор чата пользователя
     * @param city   название города
     * @return найденный план или null, если плана для города нет
     * @throws SQLException если произошла ошибка при работе с базой данных
     */
    public TripPlan findPlan(long chatId, String city) throws SQLException {
        Optional<TripPlan> plan = storage.findPlan(chatId, city);

        if (plan.isPresent()) {
            return plan.get();
        }

        return null;
    }

    /**
     * Добавляет место в план путешествия на указанный день.
     *
     * @param chatId   идентификатор чата пользователя
     * @param planId   идентификатор плана
     * @param date     дата дня, на который добавляется место
     * @param category категория места (food, culture или attractions)
     * @param place    добавляемое место
     * @return true, если место было добавлено, иначе false
     * @throws SQLException если произошла ошибка при работе с базой данных
     */
    public boolean addPlannedPlace(long chatId, long planId, LocalDate date,
                                   String category, Place place) throws SQLException {
        return storage.addPlace(chatId, planId, date, category, place);
    }

    /**
     * Изменяет название и адрес места в плане путешествия.
     *
     * @param chatId  идентификатор чата пользователя
     * @param planId  идентификатор плана
     * @param placeId идентификатор изменяемого места
     * @param place   место с новыми значениями названия и адреса
     * @return true, если место было изменено, иначе false
     * @throws SQLException если произошла ошибка при работе с базой данных
     */
    public boolean editPlannedPlace(long chatId, long planId,
                                    long placeId, Place place) throws SQLException {
        return storage.updatePlace(chatId, planId, placeId, place);
    }

    /**
     * Удаляет место из плана путешествия.
     *
     * @param chatId  идентификатор чата пользователя
     * @param planId  идентификатор плана
     * @param placeId идентификатор удаляемого места
     * @return true, если место было удалено, иначе false
     * @throws SQLException если произошла ошибка при работе с базой данных
     */
    public boolean deletePlannedPlace(long chatId, long planId, long placeId) throws SQLException {
        return storage.deletePlace(chatId, planId, placeId);
    }

    /**
     * Возвращает все места плана на указанный день.
     *
     * @param chatId идентификатор чата пользователя
     * @param planId идентификатор плана
     * @param date   дата дня
     * @return список мест на этот день (пустой, если мест нет)
     * @throws SQLException если произошла ошибка при работе с базой данных
     */
    public List<PlannedPlace> getPlaces(long chatId, long planId, LocalDate date) throws SQLException {
        return storage.getPlaces(chatId, planId, date);
    }

    /**
     * Возвращает даты периода, на которые в плане ещё нет ни одного места.
     * Проверяет каждый день, начиная с даты начала, в течение заданного
     * количества дней.
     *
     * @param chatId идентификатор чата пользователя
     * @param planId идентификатор плана
     * @param start  дата начала периода
     * @param period количество проверяемых дней
     * @return список дат, на которые нет запланированных мест
     * @throws SQLException если произошла ошибка при работе с базой данных
     */
    public List<LocalDate> allDayFilled(long chatId, long planId, LocalDate start, int period) throws SQLException {
        List<LocalDate> dates = new ArrayList<>();

        for (int i = 0; i < period; i++) {
            LocalDate date = start.plusDays(i);

            if (getPlaces(chatId, planId, date).isEmpty()) {
                dates.add(date);
            }

        }

        return dates;
    }

    /**
     * Формирует текст со списком городов, для которых у пользователя
     * есть планы. Каждый город записывается с новой строки с отступом.
     *
     * @param chatId идентификатор чата пользователя
     * @return строка со списком городов
     * @throws SQLException если произошла ошибка при работе с базой данных
     */
    public String getPlannedCities(long chatId) throws SQLException {
        List<TripPlan> plans = storage.getPlans(chatId);
        List<String> cities = new ArrayList<>();

        for (TripPlan plan : plans) {
            cities.add("\t\t\t\t\t" + plan.getCity());
        }

        return String.join("\n", cities);
    }

    /**
     * Находит место в плане на день по его номеру в отображаемом списке.
     * Места сортируются по категориям в том же порядке, что и в тексте плана
     * на день: сначала еда, затем культура, затем развлечения. Нумерация
     * начинается с единицы.
     *
     * @param chatId идентификатор чата пользователя
     * @param planId идентификатор плана
     * @param date   дата дня
     * @param num    номер места в списке дня
     * @return найденное место или null, если номер выходит за границы списка
     * @throws SQLException если произошла ошибка при работе с базой данных
     */
    public PlannedPlace findPlannedPlace(long chatId, long planId, LocalDate date, int num) throws SQLException {
        List<PlannedPlace> places = getPlaces(chatId, planId, date);

        List<PlannedPlace> food = new ArrayList<>();
        List<PlannedPlace> culture = new ArrayList<>();
        List<PlannedPlace> attractions = new ArrayList<>();

        for (PlannedPlace place : places) {
            switch (place.getCategory()) {
                case "food" -> {
                    food.add(place);
                }
                case "culture" -> {
                    culture.add(place);
                }
                case "attractions" -> {
                    attractions.add(place);
                }
            }
        }

        List<PlannedPlace> sortedPlaces = new ArrayList<>();
        sortedPlaces.addAll(food);
        sortedPlaces.addAll(culture);
        sortedPlaces.addAll(attractions);

        if (num < 1 || num > sortedPlaces.size()) {
            return null;
        }

        return sortedPlaces.get(num - 1);
    }

    /**
     * Формирует текст плана на день. Места группируются по категориям
     * (еда, культура, развлечения), перед каждой группой добавляется
     * заголовок. Места нумеруются сквозной нумерацией с единицы.
     * Если на день нет мест, возвращает пустую строку.
     *
     * @param chatId идентификатор чата пользователя
     * @param planId идентификатор плана
     * @param date   дата дня
     * @return текст плана на день
     * @throws SQLException если произошла ошибка при работе с базой данных
     */
    public String getFormatDayPlan(long chatId, long planId, LocalDate date) throws SQLException {
        List<PlannedPlace> places = getPlaces(chatId, planId, date);

        List<String> food = new ArrayList<>();
        List<String> culture = new ArrayList<>();
        List<String> attractions = new ArrayList<>();

        for (PlannedPlace place : places) {
            switch (place.getCategory()) {
                case "food" -> {
                    food.add(place.format());
                }
                case "culture" -> {
                    culture.add(place.format());
                }
                case "attractions" -> {
                    attractions.add(place.format());
                }
            }
        }

        List<String> dayPlan = new ArrayList<>();

        if (!food.isEmpty()) {
            dayPlan.add(FOOD);
            dayPlan.addAll(food);
        }

        if (!culture.isEmpty()) {
            dayPlan.add(CULTURE);
            dayPlan.addAll(culture);
        }

        if (!attractions.isEmpty()) {
            dayPlan.add(ATTRACTIONS);
            dayPlan.addAll(attractions);
        }

        int num = 0;
        List<String> result = new ArrayList<>();
        for (String place : dayPlan) {
            if (!place.equals(FOOD) && !place.equals(CULTURE) && !place.equals(ATTRACTIONS)) {
                num++;
                result.add("\t\t\t\t\t\t\t" + num + ") " + place);
            } else {
                result.add(place);
            }
        }

        return String.join("\n", result);
    }
}
