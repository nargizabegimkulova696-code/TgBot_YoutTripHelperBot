package org.example.task6;

import org.example.command.places.Place;
import org.example.storage.plans.PlannedPlace;
import org.example.storage.plans.TripPlan;
import org.example.storage.plans.TripPlanRepository;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;

/**
 * Хранит планы пользователей и места по дням в памяти одного теста
 */
public class FakeTripPlanStorage implements TripPlanRepository {
    /**
     * Планы каждого пользователя
     */
    private final Map<Long, List<TripPlan>> plans = new HashMap<>();

    /**
     * Места каждого плана в порядке добавления
     */
    private final Map<Long, List<PlannedPlace>> places = new HashMap<>();

    /**
     * Идентификатор следующего плана
     */
    private long nextPlanId = 1;

    /**
     * Идентификатор следующего места
     */
    private long nextPlaceId = 1;

    @Override
    public TripPlan createPlan(long ownerId, String city, LocalDate start, LocalDate end)
            throws SQLException {
        if (end.isBefore(start) || end.isAfter(start.plusDays(9))) {
            throw new SQLException("Период должен составлять от одного до десяти дней");
        }
        if (findPlan(ownerId, city).isPresent()) {
            throw new SQLException("План для этого города уже существует");
        }
        TripPlan plan = new TripPlan(nextPlanId++, city, start, end);
        plans.computeIfAbsent(ownerId, key -> new ArrayList<>()).add(plan);
        places.put(plan.getId(), new ArrayList<>());
        return copyPlan(plan);
    }

    @Override
    public List<TripPlan> getPlans(long ownerId) {
        return plans.getOrDefault(ownerId, List.of()).stream()
                .sorted(Comparator.comparing(TripPlan::getStartDate).thenComparingLong(TripPlan::getId))
                .map(this::copyPlan)
                .toList();
    }

    @Override
    public Optional<TripPlan> findPlan(long ownerId, String city) {
        return getPlans(ownerId).stream().filter(plan -> plan.getCity().equals(city)).findFirst();
    }

    @Override
    public List<PlannedPlace> getPlaces(long ownerId, long planId, LocalDate date) {
        if (ownedPlan(ownerId, planId).isEmpty()) {
            return List.of();
        }
        return places.get(planId).stream().filter(place -> place.getDate().equals(date))
                .map(place -> new PlannedPlace(place.getId(), date, place.getCategory(),
                        place.getName(), place.getAddress()))
                .toList();
    }

    @Override
    public boolean addPlace(long ownerId, long planId, LocalDate date, String category, Place place) {
        Optional<TripPlan> plan = ownedPlan(ownerId, planId);
        if (plan.isEmpty() || date.isBefore(plan.get().getStartDate()) || date.isAfter(plan.get().getEndDate())) {
            return false;
        }
        return places.get(planId).add(new PlannedPlace(nextPlaceId++, date, category,
                place.getName(), place.getAddress()));
    }

    @Override
    public boolean updatePlace(long ownerId, long planId, long placeId, Place place) {
        if (ownedPlan(ownerId, planId).isEmpty()) {
            return false;
        }
        for (PlannedPlace saved : places.get(planId)) {
            if (saved.getId() == placeId) {
                saved.setName(place.getName());
                saved.setAddress(place.getAddress());
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean deletePlace(long ownerId, long planId, long placeId) {
        return ownedPlan(ownerId, planId).isPresent()
                && places.get(planId).removeIf(place -> place.getId() == placeId);
    }

    @Override
    public boolean deletePlan(long ownerId, long planId) {
        Optional<TripPlan> plan = ownedPlan(ownerId, planId);
        if (plan.isEmpty()) {
            return false;
        }
        plans.get(ownerId).remove(plan.get());
        places.remove(planId);
        return true;
    }

    /**
     * Ищет запись плана среди планов владельца
     */
    private Optional<TripPlan> ownedPlan(long ownerId, long planId) {
        return plans.getOrDefault(ownerId, List.of()).stream()
                .filter(plan -> plan.getId() == planId).findFirst();
    }

    /**
     * Копирует план для передачи в диалог
     */
    private TripPlan copyPlan(TripPlan plan) {
        return new TripPlan(plan.getId(), plan.getCity(), plan.getStartDate(), plan.getEndDate());
    }
}
