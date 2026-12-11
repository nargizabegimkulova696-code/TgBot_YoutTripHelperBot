package org.example.storage.plans;

import org.example.command.places.Place;

import java.sql.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Хранилище планов поездок одной платформы в SQLite
 */
public class TripPlanStorage implements TripPlanRepository {
    /**
     * JDBC-адрес базы данных
     */
    private final String url;

    /**
     * Платформа, которой принадлежат планы этого хранилища
     */
    private final String platform;

    /**
     * Создаёт таблицы планов и запланированных мест, если их ещё нет
     *
     * @param url      JDBC-адрес базы данных
     * @param platform постоянный идентификатор платформы
     */
    public TripPlanStorage(String url, String platform) {
        this.url = url;
        this.platform = platform;

        try (Connection connection = DriverManager.getConnection(url);
             Statement statement = connection.createStatement()) {
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS trip_plans (
                        id         INTEGER PRIMARY KEY AUTOINCREMENT,
                        platform   TEXT NOT NULL,
                        owner_id   INTEGER NOT NULL,
                        city       TEXT NOT NULL,
                        start_day  INTEGER NOT NULL,
                        end_day    INTEGER NOT NULL,
                        CHECK (end_day - start_day BETWEEN 0 AND 9),
                        UNIQUE (platform, owner_id, city)
                    )
                    """);
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS trip_plan_places (
                        id          INTEGER PRIMARY KEY AUTOINCREMENT,
                        plan_id     INTEGER NOT NULL REFERENCES trip_plans(id) ON DELETE CASCADE,
                        visit_day   INTEGER NOT NULL,
                        category    TEXT NOT NULL,
                        name        TEXT NOT NULL,
                        address     TEXT NOT NULL
                    )
                    """);
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS trip_plan_reminders (
                        plan_id INTEGER NOT NULL REFERENCES trip_plans(id) ON DELETE CASCADE,
                        visit_day INTEGER NOT NULL,
                        due_ms INTEGER NOT NULL,
                        PRIMARY KEY (plan_id, visit_day)
                    )
                    """);
        } catch (SQLException e) {
            throw new IllegalStateException("Не удалось создать таблицы планов поездок", e);
        }
    }

    @Override
    public boolean saveReminder(long ownerId, long planId, LocalDate day, Instant due)
            throws SQLException {
        String sql = """
                INSERT INTO trip_plan_reminders (plan_id, visit_day, due_ms)
                SELECT id, ?, ? FROM trip_plans
                WHERE id = ? AND owner_id = ? AND platform = ? AND ? BETWEEN start_day AND end_day
                ON CONFLICT(plan_id, visit_day) DO UPDATE SET due_ms = excluded.due_ms
                """;
        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, day.toEpochDay());
            statement.setLong(2, due.toEpochMilli());
            statement.setLong(3, planId);
            statement.setLong(4, ownerId);
            statement.setString(5, platform);
            statement.setLong(6, day.toEpochDay());
            return statement.executeUpdate() == 1;
        }
    }

    @Override
    public List<Reminder> dueReminders(Instant now) throws SQLException {
        String sql = """
                SELECT p.id, p.owner_id, p.city, r.visit_day, r.due_ms
                FROM trip_plan_reminders r JOIN trip_plans p ON p.id = r.plan_id
                WHERE p.platform = ? AND r.due_ms <= ?
                ORDER BY r.due_ms, p.id, r.visit_day
                """;
        List<Reminder> result = new ArrayList<>();
        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, platform);
            statement.setLong(2, now.toEpochMilli());
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    result.add(new Reminder(rows.getLong("id"), rows.getLong("owner_id"),
                            rows.getString("city"), LocalDate.ofEpochDay(rows.getLong("visit_day")),
                            Instant.ofEpochMilli(rows.getLong("due_ms"))));
                }
            }
        }
        return result;
    }

    @Override
    public void finishReminder(Reminder reminder) throws SQLException {
        String sql = """
                DELETE FROM trip_plan_reminders WHERE visit_day = ? AND due_ms = ?
                AND plan_id IN (SELECT id FROM trip_plans WHERE id = ? AND owner_id = ? AND platform = ?)
                """;
        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, reminder.getDay().toEpochDay());
            statement.setLong(2, reminder.getDue().toEpochMilli());
            statement.setLong(3, reminder.getPlanId());
            statement.setLong(4, reminder.getOwnerId());
            statement.setString(5, platform);
            statement.executeUpdate();
        }
    }

    @Override
    public TripPlan createPlan(long ownerId, String city, LocalDate startDate, LocalDate endDate) throws SQLException {
        String sql = """
                INSERT INTO trip_plans (platform, owner_id, city, start_day, end_day)
                VALUES (?, ?, ?, ?, ?)
                RETURNING id
                """;

        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, platform);
            statement.setLong(2, ownerId);
            statement.setString(3, city);
            statement.setLong(4, startDate.toEpochDay());
            statement.setLong(5, endDate.toEpochDay());

            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) {
                    throw new SQLException("Не удалось получить ID плана поездки");
                }
                return new TripPlan(rows.getLong("id"), city, startDate, endDate);
            }
        }
    }

    @Override
    public List<TripPlan> getPlans(long ownerId) throws SQLException {
        String sql = """
                SELECT id, city, start_day, end_day
                FROM trip_plans
                WHERE platform = ? AND owner_id = ?
                ORDER BY start_day, id
                """;

        List<TripPlan> plans = new ArrayList<>();
        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, platform);
            statement.setLong(2, ownerId);

            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    plans.add(mapPlanRow(rows));
                }
            }
        }
        return plans;
    }

    @Override
    public Optional<TripPlan> findPlan(long ownerId, String city) throws SQLException {
        for (TripPlan plan : getPlans(ownerId)) {
            if (plan.getCity().equals(city)) {
                return Optional.of(plan);
            }
        }

        return Optional.empty();
    }

    @Override
    public List<PlannedPlace> getPlaces(long ownerId, long planId, LocalDate date) throws SQLException {
        String sql = """
                SELECT place.id, place.category, place.name, place.address
                FROM trip_plan_places AS place
                JOIN trip_plans AS plan ON plan.id = place.plan_id
                WHERE plan.id = ? AND plan.platform = ? AND plan.owner_id = ?
                    AND place.visit_day = ?
                ORDER BY place.id
                """;

        List<PlannedPlace> places = new ArrayList<>();
        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, planId);
            statement.setString(2, platform);
            statement.setLong(3, ownerId);
            statement.setLong(4, date.toEpochDay());

            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    places.add(new PlannedPlace(
                            rows.getLong("id"),
                            date,
                            rows.getString("category"),
                            rows.getString("name"),
                            rows.getString("address")));
                }
            }
        }
        return places;
    }

    @Override
    public boolean addPlace(long ownerId, long planId, LocalDate date, String category, Place place) throws SQLException {
        String sql = """
                INSERT INTO trip_plan_places (plan_id, visit_day, category, name, address)
                SELECT id, ?, ?, ?, ?
                FROM trip_plans
                WHERE id = ? AND platform = ? AND owner_id = ?
                    AND ? BETWEEN start_day AND end_day
                """;

        long visitDay = date.toEpochDay();
        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, visitDay);
            statement.setString(2, category);
            statement.setString(3, place.getName());
            statement.setString(4, place.getAddress());
            statement.setLong(5, planId);
            statement.setString(6, platform);
            statement.setLong(7, ownerId);
            statement.setLong(8, visitDay);
            return statement.executeUpdate() > 0;
        }
    }

    @Override
    public boolean updatePlace(long ownerId, long planId, long placeId, Place place)
            throws SQLException {
        String sql = """
                UPDATE trip_plan_places
                SET name = ?, address = ?
                WHERE id = ? AND plan_id = (
                    SELECT id FROM trip_plans WHERE id = ? AND platform = ? AND owner_id = ?
                )
                """;

        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, place.getName());
            statement.setString(2, place.getAddress());
            statement.setLong(3, placeId);
            statement.setLong(4, planId);
            statement.setString(5, platform);
            statement.setLong(6, ownerId);
            return statement.executeUpdate() > 0;
        }
    }

    @Override
    public boolean deletePlace(long ownerId, long planId, long placeId) throws SQLException {
        String sql = """
                DELETE FROM trip_plan_places
                WHERE id = ? AND plan_id = (
                    SELECT id FROM trip_plans WHERE id = ? AND platform = ? AND owner_id = ?
                )
                """;

        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, placeId);
            statement.setLong(2, planId);
            statement.setString(3, platform);
            statement.setLong(4, ownerId);
            return statement.executeUpdate() > 0;
        }
    }

    @Override
    public boolean deletePlan(long ownerId, long planId) throws SQLException {
        String sql = "DELETE FROM trip_plans WHERE id = ? AND platform = ? AND owner_id = ?";

        try (Connection connection = DriverManager.getConnection(url);
             Statement settings = connection.createStatement()) {
            settings.execute("PRAGMA foreign_keys = ON");

            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setLong(1, planId);
                statement.setString(2, platform);
                statement.setLong(3, ownerId);
                return statement.executeUpdate() > 0;
            }
        }
    }

    @Override
    public Optional<TripPlan> findPlanById(long ownerId, long planId) throws SQLException {
        String sql = """
                SELECT id, city, start_day, end_day
                FROM trip_plans
                WHERE id = ? AND owner_id = ? AND platform = ?
                """;

        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, planId);
            statement.setLong(2, ownerId);
            statement.setString(3, platform);

            try (ResultSet rows = statement.executeQuery()) {
                if (rows.next()) {
                    return Optional.of(mapPlanRow(rows));
                }
                return Optional.empty();
            }
        }
    }

    /**
     * Преобразует текущую строку результата запроса в план поездки
     */
    private TripPlan mapPlanRow(ResultSet row) throws SQLException {
        return new TripPlan(
                row.getLong("id"),
                row.getString("city"),
                LocalDate.ofEpochDay(row.getLong("start_day")),
                LocalDate.ofEpochDay(row.getLong("end_day")));
    }
}