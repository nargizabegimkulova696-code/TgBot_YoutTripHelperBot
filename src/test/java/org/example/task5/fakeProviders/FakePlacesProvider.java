package org.example.task5.fakeProviders;

import org.example.command.places.Place;
import org.example.command.places.PlacesProvider;

import java.io.IOException;
import java.util.List;

public class FakePlacesProvider implements PlacesProvider {
    public List<Place> getPlaces(String city, String tag) throws IOException {

        if (tag.equals("tag:movie")) {
            throw new IOException("API нет");
        }

        if (tag.equals("tag:bakeries")) {
            return List.of(
                    new Place("Французский пекарь", "ул. Ленина, 1"),
                    new Place("Дом Хлеба", "ул. Тургенева, 4"),
                    new Place("Поль Бейкери", "ул. Ленина, 5"),
                    new Place("Добрый пекарь", "ул. Московская, 6")
            );
        }


        if (tag.equals("tag:monuments")) {
            return List.of(
                    new Place("свт. Макарий Московский", "Соборная площадь"),
                    new Place("свт. Симон Московский", "Соборная площадь"),
                    new Place("свт. Филипп II Московский", "Соборная площадь")
            );
        }

        if (!tag.equals("tag:shopping")) {
            return List.of();
        }

        return List.of(
                new Place("Пассаж", "улица Вайнера, 9"),
                new Place("Сити-центр", "проспект Ленина, 50"),
                new Place("Гринвич", "улица 8 Марта, 46"),
                new Place("Алатырь", "улица Малышева, 5"),
                new Place("ТРЦ Апельсин", "улица Блюхера, 39"));
    }

    ;
}
