package org.example.paging.tripPlan;

import java.time.LocalDate;

/**
 * Хранит данные callback кнопок дня путешествия.
 * Пример: "day:2026:12:1"
 */
public class DayCallback {
    /**
     * Начало callback кнопки
     */
    private static final String DAY_PREFIX = "day:";

    /**
     * При split(":") "day:2026:12:1"
     * в массиве строк должно содержаться 4 части callback кнопки
     */
    private static final int DATA_ARGUMENTS_LENGTH = 4;

    /**
     * Год
     */
    private final int year;

    /**
     * Месяц
     */
    private final int month;

    /**
     * День
     */
    private final int day;

    /**
     * Создает хранилище даты дня от LocalDate
     *
     * @param data - дата дня, тип которой LocalDate
     */
    public DayCallback(LocalDate data) {
        this.year = data.getYear();
        this.month = data.getMonthValue();
        this.day = data.getDayOfMonth();
    }

    /**
     * Создает хранилище даты пользователя
     *
     * @param text - текстовое сообщение пользователя
     * @throws IllegalArgumentException - если сообщение не является callback кнопки дня, то исключения
     */
    public DayCallback(String text) {
        String[] dataParts = text.split(":");

        if (!text.startsWith(DAY_PREFIX) || dataParts.length != DATA_ARGUMENTS_LENGTH) {
            throw new IllegalArgumentException("Введенный текст не является нажатием кнопки");
        }

        this.year = Integer.parseInt(dataParts[1]);
        this.month = Integer.parseInt(dataParts[2]);
        this.day = Integer.parseInt(dataParts[3]);
    }

    /**
     * Создает callback дня
     *
     * @return - String, например, "day:2026:12:1"
     */
    public String createCallback() {
        return DAY_PREFIX + year + ":" + month + ":" + day;
    }

    /**
     * Создает текст, отображаемый на кнопке
     *
     * @return - String, например, "12.10"
     */
    public String createData() {
        return day + "." + month;
    }

    /**
     * @return - возврат даты, тип LocalDate
     */
    public LocalDate getDate() {
        return LocalDate.of(year, month, day);
    }

    /**
     * Проверка для пейджинга есть ли следующий день
     *
     * @param end - сравнения текущего дня с конечным
     *            из периода плана на путешествие
     * @return - true если существует следующий, иначе false
     */
    public boolean hasNextDay(LocalDate end) {
        LocalDate current = LocalDate.of(year, month, day).plusDays(1);
        return current.isBefore(end) || current.isEqual(end);
    }

    /**
     * Проверка для пейджинга есть ли предыдущий день
     *
     * @param start - сравнения текущего дня с начальным
     *              из периода плана на путешествие
     * @return - true если существует предыдущий, иначе false
     */
    public boolean hasPreviousDay(LocalDate start) {
        LocalDate current = LocalDate.of(year, month, day).minusDays(1);
        return current.isAfter(start) || current.isEqual(start);
    }
}
