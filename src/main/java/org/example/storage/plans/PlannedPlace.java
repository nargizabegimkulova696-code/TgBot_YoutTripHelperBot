package org.example.storage.plans;

import org.example.command.places.Place;

import java.time.LocalDate;

/**
 * Место, сохранённое на один из дней поездки
 */
public class PlannedPlace extends Place {
    /**
     * Идентификатор записи в плане
     */
    private final long id;

    /**
     * Дата посещения
     */
    private final LocalDate date;

    /**
     * Категория места
     */
    private final String category;

    /**
     * Создаёт запись о запланированном месте
     *
     * @param id       идентификатор записи в плане
     * @param date     дата посещения
     * @param category категория места
     * @param name     название места
     * @param address  адрес места
     */
    public PlannedPlace(long id, LocalDate date, String category, String name, String address) {
        super(name, address);
        this.id = id;
        this.date = date;
        this.category = category;
    }

    /**
     * Идентификатор записи в плане
     */
    public long getId() {
        return id;
    }

    /**
     * Дата посещения
     */
    public LocalDate getDate() {
        return date;
    }

    /**
     * Категория места
     */
    public String getCategory() {
        return category;
    }
}