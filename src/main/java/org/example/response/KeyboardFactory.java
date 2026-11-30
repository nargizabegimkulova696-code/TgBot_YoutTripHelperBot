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
                add(keyboard, "о городе", "cat:about_city");
                add(keyboard, "погода", "cat:weather");
                add(keyboard, "еда", "cat:food");
                add(keyboard, "культура", "cat:culture");
                add(keyboard, "развлечения", "cat:attractions");
                add(keyboard, "избранное", "cat:favourites");
            }

            case CATEGORY_ABOUT_CITY -> {
                add(keyboard, "погода", "cat:weather");
                add(keyboard, "еда", "cat:food");
                add(keyboard, "культура", "cat:culture");
                add(keyboard, "развлечения", "cat:attractions");
                add(keyboard, "избранное", "cat:favourites");
            }

            case CATEGORY_WEATHER -> {
                add(keyboard, "о городе", "cat:about_city");
                add(keyboard, "еда", "cat:food");
                add(keyboard, "культура", "cat:culture");
                add(keyboard, "развлечения", "cat:attractions");
                add(keyboard, "избранное", "cat:favourites");
            }

            case CATEGORY_FOOD -> {
                add(keyboard, "рестораны", "tag:restaurants");
                add(keyboard, "кафе", "tag:cafe");
                add(keyboard, "пекарни", "tag:bakeries");
                add(keyboard, "пиццерии", "tag:pizzerias");
                add(keyboard, "фастфуд", "tag:fastfood");
            }

            case CATEGORY_CULTURE -> {
                add(keyboard, "музеи", "tag:museums");
                add(keyboard, "храмы", "tag:temples");
                add(keyboard, "исторические здания", "tag:historical_buildings");
                add(keyboard, "памятники", "tag:monuments");
                add(keyboard, "театры", "tag:theaters");
            }

            case CATEGORY_ATTRACTIONS -> {
                add(keyboard, "ТРЦ", "tag:shopping");
                add(keyboard, "парки аттракционов", "tag:attraction_parks");
                add(keyboard, "кино", "tag:movie");
                add(keyboard, "зоопарки", "tag:zoos");
                add(keyboard, "природа и виды", "tag:nature");
            }
        }

        add(keyboard, "назад", "cat:back");
        return keyboard;
    }

    /**
     * Кнопки под страницей мест: "далее" - если есть следующая страница,
     * "назад" - на предыдущую страницу, а с первой страницы - к выбору тега
     * "добавить место" - добавить место в общий список мест
     * "редактировать и удалить место" - если пользователь добавлял места в общий список
     * "добавить в избранное" - пользователь может добавить место из общего списка мест в избранное
     * @param tag  тег, места которого показаны
     * @param page показанная страница
     */
    public List<List<Button>> pageBuild(String tag, Page<?> page, boolean flag) {
        List<List<Button>> keyboard = new ArrayList<>();

        add(keyboard, "добавить в избранное", "com:add_favourites");
        add(keyboard, "добавить место", "com:add_place");

        if (flag) {
            add(keyboard, "редактировать место", "com:edit_place");
            add(keyboard, "удалить место", "com:delete_place");
        }

        if (page.hasNext()) {
            add(keyboard, "далее", new PageCallback(tag, page.getNumber() + 1).toData());
        }

        if (page.hasPrevious()) {
            add(keyboard, "назад", new PageCallback(tag, page.getNumber() - 1).toData());
        } else {
            add(keyboard, "назад", "cat:back");
        }

        return keyboard;
    }

    /**
     * Клавиатура для выбора сохранить/отменить
     * промежуточные изменения места в состоянии ADD_PLACE, EDIT_PLACE
     */
    public List<List<Button>> chooseSaveOrCancelInAddEditPlacesBuild() {
        List<List<Button>> keyboard = new ArrayList<>();

        add(keyboard, "сохранить", "com:save");
        add(keyboard, "отменить", "com:cancel");

        return keyboard;
    }

    /**
     * Клавиатура для удаления места, добавленного пользователем
     */
    public List<List<Button>> chooseForDeleteInPlacesBuild() {
        List<List<Button>> keyboard = new ArrayList<>();

        add(keyboard, "удалить", "com:save");
        add(keyboard, "отменить", "com:cancel");

        return keyboard;
    }

    /**
     * Клавиатура для финального ответа в избранном (при просмотре мест)
     */
    public List<List<Button>> favouriteForReadBuild() {
        List<List<Button>> keyboard = new ArrayList<>();

        add(keyboard, "удалить", "com:delete_favourites");
        add(keyboard, "назад", "cat:back");

        return keyboard;
    }

    /**
     * Клавиатура избранного, чтобы перейти к добавлению мест
     */
    public List<List<Button>> favouriteChooseCategoryBuild() {
        List<List<Button>> keyboard = new ArrayList<>();

        add(keyboard, "еда", "cat:food");
        add(keyboard, "культура", "cat:culture");
        add(keyboard, "развлечения", "cat:attractions");
        add(keyboard, "назад", "cat:back");

        return keyboard;
    }

    /**
     * Создает клавиатуру пользователю
     * для выбора категории в избранном
     */
    public List<List<Button>> chooseCategoryInFavouritesBuild(List<String> categories) {
        List<List<Button>> keyboard = new ArrayList<>();

        for (String category : categories) {
            String[] parts = category.split("\\|");

            String name = parts[0];
            String callback = parts[1];

            add(keyboard, name, callback);
        }

        add(keyboard, "назад", "cat:back");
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
