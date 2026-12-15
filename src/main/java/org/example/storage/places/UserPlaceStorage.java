package org.example.storage.places;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Хранилище пользовательских мест одной платформы в SQLite
 */
public class UserPlaceStorage implements UserPlaceRepository {

    /**
     * JDBC-адрес базы данных
     */
    private final String url;

    /**
     * Платформа, которой принадлежат записи этого хранилища
     */
    private final String platform;

    /**
     * Создаёт таблицу пользовательских мест, если её ещё нет
     *
     * @param url JDBC-адрес базы данных
     * @param platform постоянный идентификатор платформы
     */
    public UserPlaceStorage(String url, String platform) {
        this.url = url;
        this.platform = platform;

        try (Connection connection = DriverManager.getConnection(url);
             Statement statement = connection.createStatement()) {
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS user_places (
                        id       INTEGER PRIMARY KEY AUTOINCREMENT,
                        chat_id  INTEGER NOT NULL,
                        platform TEXT NOT NULL,
                        city     TEXT NOT NULL,
                        category TEXT NOT NULL,
                        tag      TEXT NOT NULL,
                        name     TEXT NOT NULL,
                        address  TEXT NOT NULL
                    )
                    """);
        } catch (SQLException e) {
            throw new IllegalStateException("Не удалось создать таблицу пользовательских мест", e);
        }
    }

    @Override
    public List<UserPlace> getPlaces(long chatId, String city, String tag)
            throws SQLException {
        String sql = """
                SELECT id, category, tag, name, address
                FROM user_places
                WHERE chat_id = ? AND city = ? AND tag = ? AND platform = ?
                ORDER BY id
                """;

        List<UserPlace> places = new ArrayList<>();

        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, chatId);
            statement.setString(2, city);
            statement.setString(3, tag);
            statement.setString(4, platform);

            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    places.add(new UserPlace(
                            rows.getLong("id"),
                            rows.getString("category"),
                            rows.getString("tag"),
                            rows.getString("name"),
                            rows.getString("address")));
                }
            }
        }
        return places;
    }

    @Override
    public void addUserPlace(long chatId, String city, String category, String tag,
                             String name, String address) throws SQLException {
        String sql = """
                INSERT INTO user_places (chat_id, city, category, tag, name, address, platform)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, chatId);
            statement.setString(2, city);
            statement.setString(3, category);
            statement.setString(4, tag);
            statement.setString(5, name);
            statement.setString(6, address);
            statement.setString(7, platform);
            statement.executeUpdate();
        }
    }

    @Override
    public boolean updateUserPlace(long chatId, long id, String name, String address)
            throws SQLException {
        String sql = """
                UPDATE user_places
                SET name = ?, address = ?
                WHERE id = ? AND chat_id = ? AND platform = ?
                """;

        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            statement.setString(2, address);
            statement.setLong(3, id);
            statement.setLong(4, chatId);
            statement.setString(5, platform);
            return statement.executeUpdate() > 0;
        }
    }

    @Override
    public boolean deleteUserPlace(long chatId, long id) throws SQLException {
        String sql = "DELETE FROM user_places WHERE id = ? AND chat_id = ? AND platform = ?";

        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            statement.setLong(2, chatId);
            statement.setString(3, platform);
            return statement.executeUpdate() > 0;
        }
    }
}