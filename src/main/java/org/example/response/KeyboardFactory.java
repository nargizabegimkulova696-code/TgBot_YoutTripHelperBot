package org.example.response;

import org.example.paging.categoriesByPlaces.Page;
import org.example.paging.categoriesByPlaces.PageCallback;
import org.example.paging.tripPlan.DayCallback;
import org.example.session.DialogState;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Класс инициализирует список категорий, доступных пользователю после выбора города
 */
public class KeyboardFactory {
    /**
     * Метод создает список, состоящий из доступных пользователю категорий или тегов
     * @param state - по состоянию пользователя определяется какой список категорий ему доступен на текущем
     *              уровне диалога с ботом
     */
    public List<List<Button>> build(DialogState state) {
        List<List<Button>> keyboard = new ArrayList<>();

        switch (state) {
            case WAITING_FOR_CITY -> {
                return keyboard;
            }
            case CITY_SELECTED -> {
                keyboard.add(List.of(
                        new Button("🍴 Где поесть", "cat:food"),
                        new Button("🏛 Что посмотреть", "cat:culture"),
                        new Button("🎡 Чем заняться", "cat:attractions")));
                keyboard.add(List.of(
                        new Button("📖 О городе", "cat:about_city"),
                        new Button("🌤 Погода", "cat:weather")));
                keyboard.add(List.of(
                        new Button("🗓️ Планы путешествий", "cat:trip_plan"),
                        new Button("⭐ Избранное", "cat:favourites")));

                add(keyboard, "↩ Сменить город", "cat:back");
                return keyboard;
            }

            case CATEGORY_ABOUT_CITY -> {
                keyboard.add(List.of(
                        new Button("🏛 Что посмотреть", "cat:culture"),
                        new Button("🌤 Погода", "cat:weather")));
                add(keyboard, "🍴 Где поесть", "cat:food");
                add(keyboard, "↩ К меню города", "cat:back");
                return keyboard;
            }

            case CATEGORY_WEATHER -> {
                keyboard.add(List.of(
                        new Button("📖 О городе", "cat:about_city"),
                        new Button("🏛 Что посмотреть", "cat:culture")));
                add(keyboard, "↩ К меню города", "cat:back");
                return keyboard;
            }

            case CATEGORY_FOOD -> {
                keyboard.add(List.of(
                        new Button("🍝 Рестораны", "tag:restaurants"),
                        new Button("🍴 Кафе", "tag:cafe")));
                keyboard.add(List.of(
                        new Button("🥖 Пекарни", "tag:bakeries"),
                        new Button("🍕 Пиццерии", "tag:pizzerias")));
                add(keyboard, "🍔 Фастфуд", "tag:fastfood");
            }

            case CATEGORY_CULTURE -> {
                keyboard.add(List.of(
                        new Button("🏛 Музеи", "tag:museums"),
                        new Button("🏰 Храмы", "tag:temples")));
                keyboard.add(List.of(
                        new Button("🗿 Памятники", "tag:monuments"),
                        new Button("🎭 Театры", "tag:theaters")));
                add(keyboard, "🗽 Исторические здания", "tag:historical_buildings");
            }

            case CATEGORY_ATTRACTIONS -> {
                keyboard.add(List.of(
                        new Button("🛍 ТРЦ", "tag:shopping"),
                        new Button("🎡 Парки аттракционов", "tag:attraction_parks")));
                keyboard.add(List.of(
                        new Button("🎬 Кино", "tag:movie"),
                        new Button("🦁 Зоопарки", "tag:zoos")));
                add(keyboard, "🌿 Природа и виды", "tag:nature");
            }
            // Если мы находимся в тегах, то у нас кнопка "назад" будет носить другой смысл;
            // Поэтому мы самым милым способом выходим из build
            case IN_TAG_FOOD, IN_TAG_CULTURE, IN_TAG_ATTRACTIONS -> {
                return List.of(List.of(new Button("↩ К тегам", "cat:back")));
            }
        }

        add(keyboard, "↩ Назад", "cat:back");
        return keyboard;
    }

    /**
     * Собирает кнопки страницы мест и возврата к тегам
     *
     * @param tag тег, места которого показаны
     * @param page текущая страница мест
     * @param hasUserPlaces есть ли у пользователя собственные места в теге
     */
    public List<List<Button>> pageBuild(String tag, Page<?> page, boolean hasUserPlaces) {
        List<List<Button>> keyboard = new ArrayList<>();
        List<Button> navigation = new ArrayList<>();

        if (page.hasPrevious()) {
            navigation.add(new Button("◀ Назад",
                    new PageCallback(tag, page.getNumber() - 1).toData()));
        }

        if (page.hasNext()) {
            navigation.add(new Button("Далее ▶",
                    new PageCallback(tag, page.getNumber() + 1).toData()));
        }

        if (!navigation.isEmpty()) {
            keyboard.add(navigation);
        }

        if (hasUserPlaces) {
            keyboard.add(List.of(
                    new Button("＋ Добавить место", "com:add_place"),
                    new Button("✏️ Изменить", "com:edit_place"),
                    new Button("🗑️ Удалить", "com:delete_place")));
        } else {
            add(keyboard, "＋ Добавить место", "com:add_place");
        }

        keyboard.add(List.of(
                new Button("🌍 В план\nна путешествие", "com:add_planned_place_in_tag_state"),
                new Button("⭐ В избранное", "com:add_favourites")
        ));

        add(keyboard, "↩ К тегам", "cat:back");

        return keyboard;
    }

    /**
     * Кнопки подтверждения и отмены добавления или редактирования места
     */
    public List<List<Button>> chooseSaveOrCancelInAddEditPlacesBuild() {
        return List.of(List.of(
                new Button("✓ Сохранить", "com:save"),
                new Button("Отмена", "com:cancel")));
    }

    /**
     * Кнопки подтверждения и отмены удаления места
     */
    public List<List<Button>> chooseForDeleteInPlacesBuild() {
        return List.of(List.of(
                new Button("🗑 ️Удалить", "com:save"),
                new Button("Отмена", "com:cancel")));
    }

    /**
     * Кнопки под списком сохранённых мест
     */
    public List<List<Button>> favouriteForReadBuild() {
        return List.of(
                List.of(new Button("🗑️ Удалить из избранного", "com:delete_favourites")),
                List.of(new Button("↩ Назад", "cat:back")));
    }

    /**
     * Кнопки для поиска мест, когда избранное ещё пустое
     */
    public List<List<Button>> favouriteChooseCategoryBuild() {
        return List.of(
                List.of(
                        new Button("🍴 Где поесть", "cat:food"),
                        new Button("🏛 Что посмотреть", "cat:culture")),
                List.of(new Button("🎡 Чем заняться", "cat:attractions")),
                List.of(new Button("↩ Назад", "cat:back")));
    }

    /**
     * Создает клавиатуру пользователю
     * для выбора категории в избранном
     */
    public List<List<Button>> chooseCategoryInFavouritesBuild(List<String> categories) {
        List<List<Button>> keyboard = new ArrayList<>();
        List<Button> row = new ArrayList<>(2);

        for (String category : categories) {
            String[] parts = category.split("\\|");
            row.add(new Button(parts[0], parts[1]));

            if (row.size() == 2) {
                keyboard.add(row);
                row = new ArrayList<>(2);
            }
        }

        if (!row.isEmpty()) {
            keyboard.add(row);
        }

        add(keyboard, "↩ Назад", "cat:back");
        return keyboard;
    }

    /**
     * Клавиатура кнопок при переходе в пункт планы на отпуск.
     *
     * @param flag - значение типа bool, если true, то пользователь составлял ранее планы,
     *             значит он увидит две кнопки.
     *             Соответственно false пользователь не составлял планы на отпуск и увидит одну кнопку.
     */
    public List<List<Button>> tripPlanBuild(boolean flag) {
        if (flag) {
            return List.of(List.of(
                    new Button("📝 Составить план", "com:create_plan"),
                    new Button("🗓️ Составленные планы", "com:created_plans")
            ));
        }

        return List.of(List.of(
                new Button("🖊 Составить план", "com:create_plan")
        ));
    }

    /**
     * Кнопка назад, для возврата на итерацию выше
     */
    public List<List<Button>> backBuild() {
        return List.of(List.of(
                new Button("↩ Назад", "cat:back")
        ));
    }

    /**
     * Клавиатура кнопок,
     * состоящая из дней планируемого путешествия
     */
    public List<List<Button>> daysBuilder(LocalDate day, int period) {
        List<List<Button>> keyboard = new ArrayList<>();
        List<Button> buttons = new ArrayList<>(3);

        for (int i = 0; i < period; i++) {
            DayCallback data = new DayCallback(day.plusDays(i));

            buttons.add(new Button("📆 " + data.createData(), data.createCallback()));

            if (buttons.size() == 3) {
                keyboard.add(buttons);
                buttons = new ArrayList<>(3);
            }
        }

        if (!buttons.isEmpty()) {
            keyboard.add(buttons);
        }

        keyboard.add(List.of(new Button("↩ Назад", "cat:back")));
        return keyboard;
    }

    /**
     * Создаёт клавиатуру выбора категории мест при составлении плана путешествия.
     * Содержит кнопки категорий (еда, культура, достопримечательности)
     * и кнопку возврата.
     *
     * @return клавиатура выбора категории мест
     */
    public List<List<Button>> selectCategoryByPlacesBuilder() {
        return List.of(
                List.of(
                        new Button("🍴 Где поесть", "category:food"),
                        new Button("🏛 Что посмотреть", "category:culture")),
                List.of(new Button("🎡 Чем заняться", "category:attractions")),
                List.of(new Button("↩ Назад", "cat:back")));
    }

    /**
     * Создаёт клавиатуру выбора способа добавления места в план путешествия.
     * Место можно ввести вручную (название и адрес) или выбрать из списка мест.
     * Также содержит кнопку возврата.
     *
     * @return клавиатура выбора способа добавления места
     */
    public List<List<Button>> chooseHowAddPlaceBuilder() {
        return List.of(List.of(new Button("🖊 ввести название и адрес", "com:create_trip_place"),
                        new Button("️⚖️ выбрать из списка мест", "com:select_trip_place")),
                List.of(new Button("↩ Назад", "cat:back")));
    }

    /**
     * Создаёт клавиатуру, которая показывается после добавления места в план.
     * Позволяет выбрать категорию для следующего места, завершить добавление
     * мест на день или вернуться назад.
     *
     * @param dateCallback данные кнопки с датой дня, для которого добавлялись места
     * @return клавиатура выбора следующего пункта после добавления места
     */
    public List<List<Button>> plannedPlaceIsAddedBuilder(String dateCallback) {
        return List.of(
                List.of(
                        new Button("🍴 Где поесть", "category:food"),
                        new Button("🏛 Что посмотреть", "category:culture")),
                List.of(new Button("🎡 Чем заняться", "category:attractions")),
                List.of(new Button("☑️ Готово", "com:done|" + dateCallback)),
                List.of(new Button("↩ Назад", "cat:back")));
    }

    /**
     * Создаёт клавиатуру выбора следующего дня для составления плана.
     * Кнопки дней располагаются по три в ряд. В конце добавляется кнопка
     * завершения составления плана.
     *
     * @param dates список дат, доступных для выбора
     * @return клавиатура выбора дня плана
     */
    public List<List<Button>> selectNextDayBuilder(List<LocalDate> dates) {
        List<List<Button>> keyboard = new ArrayList<>();
        List<Button> buttons = new ArrayList<>(3);

        for (LocalDate date : dates) {
            DayCallback data = new DayCallback(date);
            buttons.add(new Button("📆" + data.createData(), data.createCallback()));

            if (buttons.size() == 3) {
                keyboard.add(buttons);
                buttons = new ArrayList<>(3);
            }
        }

        if (!buttons.isEmpty()) {
            keyboard.add(buttons);
        }

        add(keyboard, "✅ завершить составление", "com:complete_trip_plan");

        return keyboard;
    }

    /**
     * Создаёт клавиатуру страницы списка мест при добавлении места в план.
     * Содержит кнопки навигации по страницам списка, кнопку добавления
     * места в план и кнопку возврата в меню города.
     *
     * @param navigation кнопки навигации по страницам списка мест
     * @return клавиатура страницы списка мест в плане путешествия
     */
    public List<List<Button>> pageInTripPlanBuild(List<Button> navigation) {
        List<List<Button>> keyboard = new ArrayList<>();

        keyboard.add(navigation);
        add(keyboard, "добавить в план", "com:add_planned_place");
        add(keyboard, "↩ В меню города", "cat:back");

        return keyboard;
    }

    /**
     * Создаёт клавиатуру страницы просмотра дня плана путешествия.
     * Содержит кнопки перехода к предыдущему и следующему дню (если они есть),
     * кнопки редактирования и удаления мест (если на день есть план),
     * кнопку возврата к списку планов.
     *
     * @param day            дата просматриваемого дня
     * @param hasNextDay     есть ли следующий день в плане
     * @param hasPreviousDay есть ли предыдущий день в плане
     * @param hasDayPlan     есть ли на этот день запланированные места
     * @return клавиатура просмотра дня плана
     */
    public List<List<Button>> viewTripPlanDayBuild(LocalDate day, boolean hasNextDay,
                                                   boolean hasPreviousDay, boolean hasDayPlan) {
        List<List<Button>> keyboard = new ArrayList<>();
        List<Button> navigation = new ArrayList<>();

        if (hasPreviousDay) {
            navigation.add(new Button("◀ предыдущий\nдень",
                    new DayCallback(day.minusDays(1)).createCallback()));
        }

        if (hasNextDay) {
            navigation.add(new Button("следующий\nдень ▶",
                    new DayCallback(day.plusDays(1)).createCallback()));
        }

        if (!navigation.isEmpty()) {
            keyboard.add(navigation);
        }

        if (hasDayPlan) {
            keyboard.add(List.of(new Button("✏️ редактировать",
                            "edit|" + new DayCallback(day).createCallback()),
                    new Button("🗑️ удалить", "delete|"
                            + new DayCallback(day).createCallback())));
        }

        add(keyboard, "↩ Назад", "com:created_plans");

        return keyboard;
    }

    /**
     * Создаёт клавиатуру для города, у которого ещё нет плана путешествия.
     * Содержит кнопку составления плана и кнопку возврата.
     *
     * @return клавиатура создания плана путешествия
     */
    public List<List<Button>> createPlanBuilder() {
        List<List<Button>> keyboard = new ArrayList<>();

        add(keyboard, "📝 Составить план", "com:create_plan");
        add(keyboard, "↩ Назад", "cat:back");

        return keyboard;
    }

    /**
     * Создаёт клавиатуру списка созданных планов путешествия.
     * Содержит кнопку удаления плана и кнопку возврата.
     *
     * @return клавиатура списка созданных планов
     */
    public List<List<Button>> createdTripPlanBuild() {
        List<List<Button>> keyboard = new ArrayList<>();

        add(keyboard, "🗑️ удалить план", "com:delete_trip_plan");
        add(keyboard, "↩ Назад", "cat:trip_plan");

        return keyboard;
    }

    /**
     * Создаёт клавиатуру выбора того, что изменить в запланированном месте:
     * название или адрес. Также содержит кнопку возврата.
     *
     * @return клавиатура выбора поля для редактирования места
     */
    public List<List<Button>> selectToEditPlannedPlace() {
        return List.of(List.of(new Button("название", "com:change:planned_place_name"),
                        new Button("адрес", "com:change:planned_place_address")),
                List.of(new Button("↩ Назад", "cat:back")));
    }

    /**
     * Создаёт клавиатуру для города, у которого уже есть план путешествия.
     * Содержит кнопку перехода к просмотру плана и кнопку возврата.
     *
     * @return клавиатура перехода к просмотру плана города
     */
    public List<List<Button>> cityHasTripPlan() {
        return List.of(List.of(new Button("👀 перейти в просмотр", "com:move_to_trip_plan")),
                List.of(new Button("↩ Назад", "cat:back")));
    }

    /**
     * Добавление кнопок в список кнопок
     */
    private void add(List<List<Button>> keyboard, String nameOfCat, String callback) {
        List<Button> button = new ArrayList<>();
        button.add(new Button(nameOfCat, callback));
        keyboard.add(button);
    }
}
