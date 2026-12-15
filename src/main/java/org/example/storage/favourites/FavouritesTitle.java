package org.example.storage.favourites;

/**
 * Избранное пользователя
 * Например: 📍 Екатеринбург: 🥗 0 · 🕌 0 · 🎡 1
 */
public class FavouritesTitle {
    /**
     * Название города
     */
    private final String city;
    /**
     * Кол-во мест в избранном по категории еда
     */
    private int foodPlacesCount = 0;
    /**
     * Кол-во мест в избранном по категории культура
     */
    private int culturePlacesCount = 0;
    /**
     * Кол-во мест в избранном по категории развлечения
     */
    private int attractionsPlacesCount = 0;

    /**
     * Конструктор избранного
     *
     * @param city - название города
     */
    public FavouritesTitle(String city) {
        this.city = city;
    }

    /**
     * Увеличивает кол-во мест в избранном категории
     *
     * @param category - категория, к которой добавляется место
     */
    public void incrementCategoryPlaces(String category) {
        switch (category) {
            case "food" -> {
                foodPlacesCount++;
            }
            case "culture" -> {
                culturePlacesCount++;
            }
            default -> {
                attractionsPlacesCount++;
            }
        }
    }

    /**
     * Форматирует избранное в:
     * ⭐ Екатеринбург: 🥗 0 · 🕌 0 · 🎡 1
     */
    public String format() {
        return String.format("⭐ %s:\t\t🥗 %d ·  🕌 %d · 🎡 %d", city, foodPlacesCount,
                culturePlacesCount, attractionsPlacesCount);
    }
}
