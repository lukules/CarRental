package org.carrental;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ReservationTest {
    private static final Instant T10 = Instant.parse("2026-12-10T10:00:00Z");
    private static final Instant T11 = Instant.parse("2026-12-10T11:00:00Z");
    private static final Instant T12 = Instant.parse("2026-12-10T12:00:00Z");
    private static final Instant T13 = Instant.parse("2026-12-10T13:00:00Z");
    private static final Instant T14 = Instant.parse("2026-12-10T14:00:00Z");

    private static final Instant D12 = Instant.parse("2026-12-12T10:00:00Z");
    private static final Instant D14 = Instant.parse("2026-12-14T10:00:00Z");
    private static final Instant D16 = Instant.parse("2026-12-16T10:00:00Z");
    private static final Instant D18 = Instant.parse("2026-12-18T10:00:00Z");

    @Test
    void shouldCreateValidReservation() {
        UUID id = UUID.randomUUID();

        Reservation r = new Reservation(id, CarType.SUV, T10, T11);

        assertEquals(id, r.id());
        assertEquals(CarType.SUV, r.type());
        assertEquals(T10, r.start());
        assertEquals(T11, r.end());
    }

    @Test
    void shouldRejectNullFields() {
        assertThrows(NullPointerException.class, () -> new Reservation(null, null, null, null));
        assertThrows(NullPointerException.class, () -> new Reservation(UUID.randomUUID(), CarType.SUV, T10, null));
        assertThrows(NullPointerException.class, () -> new Reservation(UUID.randomUUID(), CarType.SUV, null, T10));
        assertThrows(NullPointerException.class, () -> new Reservation(UUID.randomUUID(), null, T10, T12));
        assertThrows(NullPointerException.class, () -> new Reservation(null, CarType.SUV, T10, T12));
    }

    @Test
    void shouldRejectZeroLengthReservation() {
        assertThrows(IllegalArgumentException.class, () -> new Reservation(UUID.randomUUID(), CarType.SUV, T10, T10));
    }

    @Test
    void shouldRejectStartAfterEndHours() {
        assertThrows(IllegalArgumentException.class, () -> new Reservation(UUID.randomUUID(), CarType.SUV, T12, T10));
    }

    @Test
    void shouldOverlapWhenPeriodsIntersectHours() {
        Reservation r = new Reservation(UUID.randomUUID(), CarType.SUV, T10, T13);
        assertTrue(r.overlaps(T12, T14));
    }

    @Test
    void shouldNotOverlapWhenPeriodsTouchHours() {
        Reservation r = new Reservation(UUID.randomUUID(), CarType.SUV, T10, T12);
        assertFalse(r.overlaps(T12, T14));
    }

    @Test
    void shouldNotOverlapWhenPeriodsAreSeparateHours() {
        Reservation r = new Reservation(UUID.randomUUID(), CarType.SUV, T10, T11);
        assertFalse(r.overlaps(T13, T14));
    }

    @Test
    void shouldOverlapWhenPeriodsAreIdenticalHours() {
        Reservation r = new Reservation(UUID.randomUUID(), CarType.SUV, T13, T14);
        assertTrue(r.overlaps(T13, T14));
    }

    @Test
    void shouldRejectStartAfterEndDays() {
        assertThrows(IllegalArgumentException.class, () -> new Reservation(UUID.randomUUID(), CarType.SUV, D14, D12));
    }

    @Test
    void shouldOverlapWhenPeriodsIntersectDays() {
        Reservation r = new Reservation(UUID.randomUUID(), CarType.SUV, D12, D16);
        assertTrue(r.overlaps(D14, D18));
    }

    @Test
    void shouldNotOverlapWhenPeriodsTouchDays() {
        Reservation r = new Reservation(UUID.randomUUID(), CarType.SUV, D12, D14);
        assertFalse(r.overlaps(D14, D16));
    }

    @Test
    void shouldNotOverlapWhenPeriodsAreSeparateDays() {
        Reservation r = new Reservation(UUID.randomUUID(), CarType.SUV, D12, D14);
        assertFalse(r.overlaps(D16, D18));
    }

    @Test
    void shouldOverlapWhenPeriodsAreIdenticalDays() {
        Reservation r = new Reservation(UUID.randomUUID(), CarType.SUV, D12, D16);
        assertTrue(r.overlaps(D12, D16));
    }
}