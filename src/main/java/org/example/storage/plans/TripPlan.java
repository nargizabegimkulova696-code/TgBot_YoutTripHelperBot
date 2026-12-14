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
    private LocalDate startDate;

    /**
     * Последний день поездки включительно
     */
    private LocalDate endDate;

    /**
     * Последовательно создает план поездки,
     * во время диалога с пользователем
     *
     * @param city - город, для которого пользователь создает план
     */
    public TripPlan(String city) {
        this.id = 0L;
        this.city = city;
        this.startDate = null;
        this.endDate = null;
    }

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
     * Кладем значение первого дня поездки
     */
    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;}

    /**
     * Последний день поездки включительно
     */
    public LocalDate getEndDate() {
        return endDate;
    }

    /**
     * Кладем значение последнего дня поездки
     */
    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;}
}