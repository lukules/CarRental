package org.carrental;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.*;

public final class ReservationService {
    private final Fleet fleet;
    private final Clock clock;
    private final ZoneId zone;
    private final Map<CarType, List<Reservation>> reservations = new HashMap<>();
    private final Map<CarType, Object> locks = new HashMap<>();

    public ReservationService(Fleet fleet, Clock clock, ZoneId zone) {
        this.fleet = Objects.requireNonNull(fleet, "Fleet must not be null");
        this.clock = Objects.requireNonNull(clock, "Clock must not be null");
        this.zone = Objects.requireNonNull(zone, "Zone must not be null");

        for(CarType type : CarType.values()) {
            reservations.put(type, new ArrayList<>());
            locks.put(type, new Object());
        }
    }

    public ReservationResult reserve(CarType type, ZonedDateTime start, int days) {
        Objects.requireNonNull(type, "Type must not be null");
        Objects.requireNonNull(start, "Start must not be null");

        if (days <= 0) {
            throw new IllegalArgumentException("Days must be positive");
        }

        Instant from = start.toInstant();
        if (from.isBefore(Instant.now(clock))) {
            throw new IllegalArgumentException("Start must not be in the past");
        }

        Instant to = start.withZoneSameInstant(zone).plusDays(days).toInstant();
        Reservation candidate = new Reservation(UUID.randomUUID(), type, from, to);

        synchronized (locks.get(type)) {
            List<Reservation> existing = reservations.get(type);
            if (!fits(existing, candidate, fleet.capacityOf(type))) {
                return new ReservationResult.Rejected(type, RejectionReason.NO_CAR_AVAILABLE);
            }
            existing.add(candidate);
            return new ReservationResult.Confirmed(candidate);
        }
    }

    private static boolean fits(List<Reservation> existing, Reservation candidate, int capacity) {
        record Event(Instant at, int delta) {}

        List<Event> events = new ArrayList<>();
        for (Reservation r : existing) {
            if (r.overlaps(candidate.start(), candidate.end())) {
                events.add(new Event(r.start(), +1));
                events.add(new Event(r.end(), -1));
            }
        }
        events.add(new Event(candidate.start(), +1));
        events.add(new Event(candidate.end(), -1));

        events.sort(Comparator.comparing(Event::at).thenComparingInt(Event::delta));

        int inUse = 0;
        for (Event e : events) {
            inUse += e.delta();
            if (inUse > capacity) {
                return false;
            }
        }
        return true;
    }
}
