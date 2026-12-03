package org.example.storage.favourites;

import org.example.command.places.Place;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Хранилище избранных мест одной платформы в SQLite
 */
public class UserFavouriteStorage implements UserFavouriteRepository {

    /**
     * JDBC-адрес базы данных
     */
    private final String url;

    /**
     * Платформа, которой принадлежат записи этого хранилища
     */
    private final String platform;

    /**
     * Создаёт таблицу избранного, если её ещё нет
     *
     * @param url JDBC-адрес базы данных
     * @param platform постоянный идентификатор платформы
     */
    public UserFavouriteStorage(String url, String platform) {
        this.url = url;
        this.platform = platform;

        try (Connection connection = DriverManager.getConnection(url);
             Statement statement = connection.createStatement()) {
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS user_favourites (
                        id       INTEGER PRIMARY KEY AUTOINCREMENT,
                        chat_id  INTEGER NOT NULL,
                        platform TEXT NOT NULL,
                        city     TEXT NOT NULL,
                        category TEXT NOT NULL,
                        name     TEXT NOT NULL,
                        address  TEXT NOT NULL,
                        UNIQUE (chat_id, category, city, name, address, platform)
                    )
                    """);
        } catch (SQLException e) {
            throw new IllegalStateException("Не удалось создать таблицу избранного", e);
        }
    }

    @Override
    public boolean addFavourite(long chatId, String city, String category, Place place)
            throws SQLException {
        String sql = """
                INSERT INTO user_favourites (chat_id, city, category, name, address, platform)
                VALUES (?, ?, ?, ?, ?, ?)
                ON CONFLICT (chat_id, category, city, name, address, platform) DO NOTHING
                """;

        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, chatId);
            statement.setString(2, city);
            statement.setString(3, category);
            statement.setString(4, place.getName());
            statement.setString(5, place.getAddress());
            statement.setString(6, platform);
            return statement.executeUpdate() > 0;
        }
    }

    @Override
    public List<FavouritePlace> getFavourites(long chatId, String category) throws SQLException {
        String sql = """
                SELECT id, city, category, name, address
                FROM user_favourites
                WHERE chat_id = ? AND category = ? AND platform = ?
                ORDER BY id
                """;

        List<FavouritePlace> places = new ArrayList<>();
        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, chatId);
            statement.setString(2, category);
            statement.setString(3, platform);

            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    places.add(new FavouritePlace(
                            rows.getLong("id"),
                            rows.getString("city"),
                            rows.getString("category"),
                            rows.getString("name"),
                            rows.getString("address")));
                }
            }
        }
        return places;
    }

    @Override
    public boolean deleteFavourite(long chatId, long favouriteId) throws SQLException {
        String sql = "DELETE FROM user_favourites WHERE chat_id = ? AND id = ? AND platform = ?";

        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, chatId);
            statement.setLong(2, favouriteId);
            statement.setString(3, platform);
            return statement.executeUpdate() > 0;
        }
    }
}