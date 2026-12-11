package org.example.storage.plans;

import java.time.LocalDate;

/**
 * Сохранённый план поездки
 */
public class TripPlan {
    /**
     * Идентификатор плана
     */
    private final long id;

    /**
     * Город поездки
     */
    private final String city;

    /**
     * Первый день поездки
     */
    private final LocalDate startDate;

    /**
     * Последний день поездки включительно
     */
    private final LocalDate endDate;

    /**
     * Создаёт сохранённый план поездки
     *
     * @param id        идентификатор плана
     * @param city      город поездки
     * @param startDate первый день поездки
     * @param endDate   последний день поездки включительно
     */
    public TripPlan(long id, String city, LocalDate startDate, LocalDate endDate) {
        this.id = id;
        this.city = city;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    /**
     * Идентификатор плана
     */
    public long getId() {
        return id;
    }

    /**
     * Город поездки
     */
    public String getCity() {
        return city;
    }

    /**
     * Первый день поездки
     */
    public LocalDate getStartDate() {
        return startDate;
    }

    /**
     * Последний день поездки включительно
     */
    public LocalDate getEndDate() {
        return endDate;
    }

    /**
     * Проверяет, входит ли дата в период поездки
     *
     * @param date проверяемая дата
     * @return правда если дата входит в период поездки, включая первый и последний дни
     */
    public boolean containsDate(LocalDate date) {
        return !date.isBefore(startDate) && !date.isAfter(endDate);
    }
}