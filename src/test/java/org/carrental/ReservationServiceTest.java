package org.carrental;

import java.time.*;
import java.util.Map;

public class ReservationServiceTest {

    private static final ZoneId ZONE = ZoneId.of("Europe/Warsaw");
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-01T09:00:00Z"), ZONE);

    private static ReservationService serviceWith(Map<CarType, Integer> capacity) {
        return new ReservationService(new Fleet(capacity), CLOCK, ZONE);
    }

    private static ZonedDateTime at(int year, int month, int day, int hour, int minute) {
        return ZonedDateTime.of(year, month, day, hour, minute, 0, 0, ZONE);
    }

    private static ZonedDateTime dec(int day, int hour) {
        return at(2026, 12, day, hour, 0);
    }

}
