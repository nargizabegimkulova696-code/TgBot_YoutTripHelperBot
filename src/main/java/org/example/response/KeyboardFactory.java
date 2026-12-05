package org.example.response;

import org.example.paging.Page;
import org.example.paging.PageCallback;
import org.example.session.DialogState;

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
                        new Button("🏛 Что посмотреть", "cat:culture")));
                keyboard.add(List.of(
                        new Button("🎡 Чем заняться", "cat:attractions"),
                        new Button("🌤 Погода", "cat:weather")));
                keyboard.add(List.of(
                        new Button("📖 О городе", "cat:about_city"),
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

        add(keyboard, "⭐ В избранное", "com:add_favourites");
        add(keyboard, "＋ Добавить место", "com:add_place");

        if (hasUserPlaces) {
            keyboard.add(List.of(
                    new Button("Изменить", "com:edit_place"),
                    new Button("Удалить", "com:delete_place")));
        }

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
                new Button("Удалить", "com:save"),
                new Button("Отмена", "com:cancel")));
    }

    /**
     * Кнопки под списком сохранённых мест
     */
    public List<List<Button>> favouriteForReadBuild() {
        return List.of(
                List.of(new Button("Удалить из избранного", "com:delete_favourites")),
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
     * Добавление кнопок в список кнопок
     */
    private void add(List<List<Button>> keyboard, String nameOfCat, String callback) {
        List<Button> button = new ArrayList<>();
        button.add(new Button(nameOfCat, callback));
        keyboard.add(button);
    }
}
