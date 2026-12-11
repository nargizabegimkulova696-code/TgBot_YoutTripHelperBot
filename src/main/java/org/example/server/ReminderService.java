package org.example.server;

import org.example.response.Button;
import org.example.response.DialogResponse;
import org.example.storage.plans.Reminder;
import org.example.storage.plans.TripPlanRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.BiPredicate;

/**
 * Назначает и доставляет напоминания одной платформы
 */
public class ReminderService implements AutoCloseable {
    /**
     * Хранилище планов с напоминаниями
     */
    private final TripPlanRepository storage;
    /**
     * Часы с часовым поясом для ввода времени
     */
    private final Clock clock;
    /**
     * Журнал ошибок доставки
     */
    private final Logger log = LoggerFactory.getLogger(ReminderService.class);

    /**
     * Единственный поток проверки
     */
    private final ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor(
            Thread.ofPlatform().daemon().name("plan-reminders").factory());
    /**
     * Признак запуска проверки
     */
    private boolean started;

    /**
     * Создаёт сервис напоминаний для одной платформы
     *
     * @param storage хранилище планов платформы
     * @param clock   часы с часовым поясом для ввода времени
     */
    public ReminderService(TripPlanRepository storage, Clock clock) {
        this.storage = storage;
        this.clock = clock;
    }

    /**
     * Назначает напоминание накануне выбранного дня поездки
     *
     * @param ownerId идентификатор владельца
     * @param planId  идентификатор плана
     * @param day     день поездки
     * @param time    время отправки накануне
     * @return {@code true}, если напоминание сохранено
     * @throws SQLException             ошибка хранилища
     * @throws IllegalArgumentException выбранный момент отправки уже наступил
     */
    public synchronized boolean schedule(long ownerId, long planId, LocalDate day, LocalTime time)
            throws SQLException {
        Instant due = day.minusDays(1).atTime(time).atZone(clock.getZone()).toInstant();
        if (!due.isAfter(clock.instant())) {
            throw new IllegalArgumentException("Время напоминания уже прошло");
        }
        return storage.saveReminder(ownerId, planId, day, due);
    }

    /**
     * Отправляет напоминания с наступившим сроком и удаляет устаревшие
     *
     * @param sender функция доставки, возвращающая {@code true} после успешной отправки
     * @throws SQLException ошибка хранилища
     */
    public synchronized void deliverDue(BiPredicate<Long, DialogResponse> sender) throws SQLException {
        for (Reminder reminder : storage.dueReminders(clock.instant())) {
            if (!reminder.getDay().isAfter(LocalDate.now(clock))) {
                storage.finishReminder(reminder);
                continue;
            }
            try {
                if (sender.test(reminder.getOwnerId(), message(reminder))) {
                    storage.finishReminder(reminder);
                }
            } catch (RuntimeException e) {
                log.warn("Ошибка доставки напоминания для плана {}", reminder.getPlanId(), e);
            }
        }
    }

    /**
     * Формирует сообщение с кнопкой просмотра дня поездки
     *
     * @param reminder напоминание о дне поездки
     * @return сообщение для получателя
     */
    private DialogResponse message(Reminder reminder) {
        String date = reminder.getDay().format(DateTimeFormatter.ofPattern("dd.MM.uuuu"));
        String text = "Ваш план на завтра, " + date + ". Город — " + reminder.getCity();
        String callback = "plan:open:" + reminder.getPlanId() + ":" + reminder.getDay();
        return new DialogResponse(text, List.of(List.of(new Button("Посмотреть план", callback))));
    }

    /**
     * Запускает фоновую проверку напоминаний после подключения платформы
     *
     * @param sender функция доставки сообщения получателю
     */
    public synchronized void start(BiPredicate<Long, DialogResponse> sender) {
        if (started || executor.isShutdown()) {
            return;
        }
        started = true;
        executor.scheduleWithFixedDelay(() -> {
            try {
                deliverDue(sender);
            } catch (SQLException | RuntimeException e) {
                log.error("Не удалось проверить напоминания", e);
            }
        }, 0, 1, TimeUnit.MINUTES);
    }

    @Override
    public synchronized void close() {
        executor.shutdownNow();
    }
}