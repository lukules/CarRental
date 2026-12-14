package org.carrental;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.*;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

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

    @Test
    void shouldConfirmReservationWhenCarIsAvailable() {
        ReservationService service = serviceWith(Map.of(CarType.SEDAN, 1));
        ZonedDateTime start = dec(10,12);

        ReservationResult result = service.reserve(CarType.SEDAN, start, 3);

        assertEquals(ReservationStatus.CONFIRMED, result.getStatus());

        Reservation r = result.getReservation();
        assertNotNull(r);
        assertNotNull(r.id());
        assertEquals(CarType.SEDAN, r.type());
        assertEquals(start.toInstant(), r.start());
        assertEquals(dec(13, 12).toInstant(), r.end());
    }

    @Test
    void shouldConfirmUpToCapacityAndRejectNext() {
        ReservationService service = serviceWith(Map.of(CarType.SUV, 2));
        ZonedDateTime start = dec(10, 12);

        ReservationResult first = service.reserve(CarType.SUV, start, 2);
        ReservationResult second = service.reserve(CarType.SUV, start, 2);
        ReservationResult third = service.reserve(CarType.SUV, start, 2);

        assertEquals(ReservationStatus.CONFIRMED, first.getStatus());
        assertEquals(ReservationStatus.CONFIRMED, second.getStatus());
        assertEquals(ReservationStatus.REJECTED, third.getStatus());
        assertNull(third.getReservation());
        assertNotEquals(first.getReservation().id(), second.getReservation().id());
    }

    @Test
    void shouldRejectTypeWithZeroCapacity() {
        ReservationService service = serviceWith(Map.of(CarType.SEDAN, 1));

        ReservationResult result = assertDoesNotThrow(() -> service.reserve(CarType.VAN, dec(10, 12), 1));

        assertEquals(ReservationStatus.REJECTED, result.getStatus());
        assertNull(result.getReservation());
    }

    @Test
    void shouldNotBlockSedanWhenSuvsAreFullyBooked() {
        ReservationService service = serviceWith(Map.of(CarType.SUV, 1, CarType.SEDAN, 1));
        ZonedDateTime start = dec(10,12);

        assertEquals(ReservationStatus.CONFIRMED, service.reserve(CarType.SUV, start, 2).getStatus());
        assertEquals(ReservationStatus.REJECTED, service.reserve(CarType.SUV, start, 2).getStatus());

        assertEquals(ReservationStatus.CONFIRMED, service.reserve(CarType.SEDAN, start, 2).getStatus());
    }

    @Test
    void shouldAllowBackToBackResevations() {
        ReservationService service = serviceWith(Map.of(CarType.SUV, 1));

        ReservationResult first = service.reserve(CarType.SUV, dec(10, 12), 2);
        ReservationResult second = service.reserve(CarType.SUV, dec(12, 12), 2);

        assertEquals(ReservationStatus.CONFIRMED, first.getStatus());
        assertEquals(ReservationStatus.CONFIRMED, second.getStatus());
    }

    @Test
    void shouldRejectOneHourOverlapWhenFullyBooked() {
        ReservationService service = serviceWith(Map.of(CarType.SUV, 1));

        ReservationResult first = service.reserve(CarType.SUV, dec(10, 12), 2);
        ReservationResult second = service.reserve(CarType.SUV, dec(12, 11), 2);

        assertEquals(ReservationStatus.CONFIRMED, first.getStatus());
        assertEquals(ReservationStatus.REJECTED, second.getStatus());
    }

    @Test
    void shouldAllowReservationAfterRejectedOne() {
        ReservationService service = serviceWith(Map.of(CarType.SUV, 1));

        ReservationResult a = service.reserve(CarType.SUV, dec(10, 12), 2);
        ReservationResult b = service.reserve(CarType.SUV, dec(11, 12), 3);
        ReservationResult c = service.reserve(CarType.SUV, dec(12, 12), 2);

        assertEquals(ReservationStatus.CONFIRMED, a.getStatus());
        assertEquals(ReservationStatus.REJECTED, b.getStatus());
        assertEquals(ReservationStatus.CONFIRMED, c.getStatus());
    }

    @Test
    void combinedDayReservationCheck() {
        ReservationService service = serviceWith(Map.of(CarType.SUV, 1));

        // Car is reserved 4-7
        ReservationResult first = service.reserve(CarType.SUV, dec(4, 12), 3);

        ReservationResult c1 = service.reserve(CarType.SUV, dec(1, 12), 2); // 1-3 A
        ReservationResult c2 = service.reserve(CarType.SUV, dec(1, 12), 4); // 1-5 NA
        ReservationResult c3 = service.reserve(CarType.SUV, dec(5, 12), 1); // 5-6 NA
        ReservationResult c4 = service.reserve(CarType.SUV, dec(5, 12), 3); // 5-8 NA
        ReservationResult c5 = service.reserve(CarType.SUV, dec(1, 12), 7); // 1-8 NA
        ReservationResult c6 = service.reserve(CarType.SUV, dec(8, 12), 2); // 8-10 A

        assertEquals(ReservationStatus.CONFIRMED, first.getStatus());

        assertEquals(ReservationStatus.REJECTED, c2.getStatus());
        assertEquals(ReservationStatus.REJECTED, c3.getStatus());
        assertEquals(ReservationStatus.REJECTED, c4.getStatus());
        assertEquals(ReservationStatus.REJECTED, c5.getStatus());
        assertEquals(ReservationStatus.CONFIRMED, c1.getStatus());
        assertEquals(ReservationStatus.CONFIRMED, c6.getStatus());
    }

    @Test
    void shouldRejectOnlyCandidatesOverlappingAnyExistingReservation() {
        ReservationService service = serviceWith(Map.of(CarType.SUV, 1));

        ReservationResult existingA = service.reserve(CarType.SUV, dec(3, 12), 1); // 3-4
        ReservationResult existingB = service.reserve(CarType.SUV, dec(7, 12), 1); // 7-8

        ReservationResult c1 = service.reserve(CarType.SUV, dec(1, 12), 9); // 1-10 NA
        ReservationResult c2 = service.reserve(CarType.SUV, dec(1, 12), 4); // 1-5  NA
        ReservationResult c3 = service.reserve(CarType.SUV, dec(5, 12), 4); // 5-9  NA

        ReservationResult c4 = service.reserve(CarType.SUV, dec(1, 12), 1); // 1-2  A
        ReservationResult c5 = service.reserve(CarType.SUV, dec(5, 12), 1); // 5-6  A
        ReservationResult c6 = service.reserve(CarType.SUV, dec(9, 12), 1); // 9-10 A

        assertAll(
                () -> assertEquals(ReservationStatus.CONFIRMED, existingA.getStatus()),
                () -> assertEquals(ReservationStatus.CONFIRMED, existingB.getStatus()),
                () -> assertEquals(ReservationStatus.REJECTED,  c1.getStatus()),
                () -> assertEquals(ReservationStatus.REJECTED,  c2.getStatus()),
                () -> assertEquals(ReservationStatus.REJECTED,  c3.getStatus()),
                () -> assertEquals(ReservationStatus.CONFIRMED, c4.getStatus()),
                () -> assertEquals(ReservationStatus.CONFIRMED, c5.getStatus()),
                () -> assertEquals(ReservationStatus.CONFIRMED, c6.getStatus())
        );
    }


    @Test
    void shouldRejectNullType() {
        ReservationService service = serviceWith(Map.of(CarType.SUV, 1));

        assertThrows(NullPointerException.class, () -> service.reserve(null, dec(10, 12), 1));
    }

    @Test
    void shouldRejectNullStart() {
        ReservationService service = serviceWith(Map.of(CarType.SUV, 1));

        assertThrows(NullPointerException.class, () -> service.reserve(CarType.SUV, null, 1));
    }

    @Test
    void shouldRejectStartInThePast() {
        ReservationService service = serviceWith(Map.of(CarType.SUV, 1));

        assertThrows(IllegalArgumentException.class, () -> service.reserve(CarType.SUV, at(2026, 12, 1, 9, 59), 1));
    }

    @Test
    void shouldAcceptStartExactlyNow() {
        ReservationService service = serviceWith(Map.of(CarType.SUV, 1));

        ReservationResult result = service.reserve(CarType.SUV, at(2026, 12, 1, 10, 0), 1);

        assertEquals(ReservationStatus.CONFIRMED, result.getStatus());
    }



}
