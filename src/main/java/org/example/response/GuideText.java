package org.example.response;

import org.example.session.DialogState;

/**
 * Формирует тексты основных экранов путеводителя
 */
public class GuideText {
    /**
     * Приветствие при выборе города
     */
    public String welcome() {
        return "🧭 Привет, я бот — помощник в путешествиях. "
                + "Давайте подготовимся к вашему следующему путешествию!\n\n"
                + "Напишите название города. Я помогу найти интересные места, "
                + "узнать погоду и наметить прогулку.";
    }

    /**
     * Подсказка, если пользователь ещё не выбрал город
     */
    public String chooseCity() {
        return "Сначала выберите город. Для этого напишите его название.";
    }

    /**
     * Подсказка, если введённый город не найден
     */
    public String cityNotFound() {
        return "Я не нашёл такой город. Проверьте название и попробуйте ещё раз.";
    }

    /**
     * Заголовок и подсказка в меню выбранного города
     */
    public String cityMenu(String city) {
        return "📍 " + city + " → Меню города\n\nС чего начнём подготовку к поездке?";
    }

    /**
     * Название раздела для меню тегов и заголовка списка мест
     */
    public String categoryName(DialogState state) {
        return switch (state) {
            case CATEGORY_FOOD, IN_TAG_FOOD -> "Где поесть";
            case CATEGORY_CULTURE, IN_TAG_CULTURE -> "Что посмотреть";
            case CATEGORY_ATTRACTIONS, IN_TAG_ATTRACTIONS -> "Чем заняться";
            default -> "Места";
        };
    }

    /**
     * Заголовок и подсказка при выборе тега
     */
    public String tags(String city, DialogState state) {
        String hint = switch (state) {
            case CATEGORY_FOOD, IN_TAG_FOOD -> "Где хотели бы перекусить? Выберите, что поискать.";
            case CATEGORY_CULTURE, IN_TAG_CULTURE -> "Что бы хотели увидеть в городе?";
            case CATEGORY_ATTRACTIONS, IN_TAG_ATTRACTIONS -> "Как хотели бы провести время?";
            default -> "Что вас интересует?";
        };
        return "📍 " + city + " → " + categoryName(state) + "\n\n" + hint;
    }
}