package org.example.storage.plans;

import org.example.command.places.Place;

import java.sql.SQLException;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Хранилище планов поездок и запланированных мест на одной платформе
 */
public interface TripPlanRepository {
    /**
     * Сохраняет единственный план владельца для указанного города
     *
     * @param ownerId   идентификатор владельца
     * @param city      город поездки
     * @param startDate первый день поездки
     * @param endDate   последний день поездки включительно
     * @return сохранённый план с присвоенным ID
     * @throws SQLException ошибка хранилища, недопустимый период или план для города уже существует
     */
    TripPlan createPlan(long ownerId, String city, LocalDate startDate, LocalDate endDate)
            throws SQLException;

    /**
     * Возвращает планы владельца по дате начала и ID
     *
     * @param ownerId идентификатор владельца
     * @return список планов, пустой, если у владельца их нет
     * @throws SQLException ошибка хранилища
     */
    List<TripPlan> getPlans(long ownerId) throws SQLException;

    /**
     * Ищет план владельца для указанного города
     *
     * @param ownerId идентификатор владельца
     * @param city название города
     * @return найденный план или пустой результат
     * @throws SQLException ошибка хранилища
     */
    Optional<TripPlan> findPlan(long ownerId, String city) throws SQLException;

    /**
     * Возвращает места выбранного дня в порядке добавления
     *
     * @param ownerId идентификатор владельца
     * @param planId  идентификатор плана
     * @param date    дата посещения
     * @return пустой список, если мест нет или план недоступен
     * @throws SQLException ошибка хранилища
     */
    List<PlannedPlace> getPlaces(long ownerId, long planId, LocalDate date) throws SQLException;

    /**
     * Сохраняет название и адрес места в выбранном дне
     *
     * @param ownerId  идентификатор владельца
     * @param planId   идентификатор плана
     * @param date     дата посещения
     * @param category категория места
     * @param place    сохраняемое место
     * @return {@code true}, если запись добавлена в доступный план и дата входит в период
     * @throws SQLException ошибка хранилища
     */
    boolean addPlace(long ownerId, long planId, LocalDate date, String category, Place place) throws SQLException;

    /**
     * Меняет название и адрес места в доступном плане
     *
     * @param ownerId идентификатор владельца
     * @param planId  идентификатор плана
     * @param placeId идентификатор места в плане
     * @param place   новое название и адрес
     * @return {@code true}, если запись найдена и обновлена
     * @throws SQLException ошибка хранилища
     */
    boolean updatePlace(long ownerId, long planId, long placeId, Place place) throws SQLException;

    /**
     * Удаляет место из доступного плана
     *
     * @param ownerId идентификатор владельца
     * @param planId  идентификатор плана
     * @param placeId идентификатор места в плане
     * @return {@code true}, если запись удалена
     * @throws SQLException ошибка хранилища
     */
    boolean deletePlace(long ownerId, long planId, long placeId) throws SQLException;

    /**
     * Удаляет доступный план вместе с его местами
     *
     * @param ownerId идентификатор владельца
     * @param planId  идентификатор плана
     * @return {@code true}, если план удалён
     * @throws SQLException ошибка хранилища
     */
    boolean deletePlan(long ownerId, long planId) throws SQLException;

    /**
     * Сохраняет или меняет время напоминания для выбранного дня плана
     *
     * @param ownerId идентификатор владельца
     * @param planId  идентификатор плана
     * @param day     день поездки
     * @param due     момент отправки напоминания
     * @return {@code true}, если план доступен владельцу и день входит в период поездки
     * @throws SQLException ошибка хранилища
     */
    boolean saveReminder(long ownerId, long planId, LocalDate day, Instant due) throws SQLException;

    /**
     * Возвращает напоминания платформы, срок отправки которых наступил
     *
     * @param now момент проверки включительно
     * @return список напоминаний в порядке времени отправки
     * @throws SQLException ошибка хранилища
     */
    List<Reminder> dueReminders(Instant now) throws SQLException;

    /**
     * Удаляет обработанное напоминание, если время отправки совпадает с сохранённым
     *
     * @param reminder ранее полученное напоминание
     * @throws SQLException ошибка хранилища
     */
    void finishReminder(Reminder reminder) throws SQLException;

    /**
     * Ищет план владельца по идентификатору
     *
     * @param ownerId идентификатор владельца
     * @param planId  идентификатор плана
     * @return найденный план или пустой результат
     * @throws SQLException ошибка хранилища
     */
    Optional<TripPlan> findPlanById(long ownerId, long planId) throws SQLException;
}