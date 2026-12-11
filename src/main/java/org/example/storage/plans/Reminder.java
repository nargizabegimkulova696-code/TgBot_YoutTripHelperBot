package org.example.storage.plans;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Напоминание о выбранном дне поездки
 */
public class Reminder {
    /**
     * Идентификатор плана
     */
    private final long planId;

    /**
     * Идентификатор получателя
     */
    private final long ownerId;

    /**
     * Город плана
     */
    private final String city;

    /**
     * День поездки
     */
    private final LocalDate day;

    /**
     * Момент отправки
     */
    private final Instant due;

    /**
     * Создаёт напоминание о дне поездки
     *
     * @param planId  идентификатор плана
     * @param ownerId идентификатор получателя
     * @param city    город поездки
     * @param day     день поездки
     * @param due     момент отправки
     */
    public Reminder(long planId, long ownerId, String city, LocalDate day, Instant due) {
        this.planId = planId;
        this.ownerId = ownerId;
        this.city = city;
        this.day = day;
        this.due = due;
    }

    /**
     * Возвращает идентификатор плана
     *
     * @return идентификатор плана
     */
    public long getPlanId() {
        return planId;
    }

    /**
     * Возвращает идентификатор получателя
     *
     * @return идентификатор получателя
     */
    public long getOwnerId() {
        return ownerId;
    }

    /**
     * Возвращает город плана
     *
     * @return город плана
     */
    public String getCity() {
        return city;
    }

    /**
     * Возвращает день поездки
     *
     * @return день поездки
     */
    public LocalDate getDay() {
        return day;
    }

    /**
     * Возвращает момент отправки
     *
     * @return момент отправки
     */
    public Instant getDue() {
        return due;
    }
}