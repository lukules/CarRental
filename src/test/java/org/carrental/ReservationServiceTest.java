package org.carrental;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

public class ReservationServiceTest {

    private static final ZoneId ZONE = ZoneId.of("Europe/Warsaw");
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-01T09:00:00Z"), ZONE);




}
