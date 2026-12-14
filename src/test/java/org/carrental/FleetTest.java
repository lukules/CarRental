package org.carrental;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class FleetTest {

    @Test
    void shouldReturnCapacityForGivenType() {
        Map<CarType, Integer> source = new HashMap<>();
        source.put(CarType.SUV, 2);
        source.put(CarType.VAN, 3);
        Fleet fleet = new Fleet(source);

        assertEquals(2, fleet.capacityOf(CarType.SUV));
        assertEquals(3, fleet.capacityOf(CarType.VAN));
    }

    @Test
    void shouldReturnZeroWhenTypeIsMissing() {
        Map<CarType, Integer> source = new HashMap<>();
        Fleet fleet = new Fleet(source);
        assertEquals(0, fleet.capacityOf(CarType.SUV));
    }

    @Test
    void shouldRejectNegativeCount() {
        Map<CarType, Integer> source = new HashMap<>();
        source.put(CarType.SUV, -3);
        assertThrows(IllegalArgumentException.class, () -> new Fleet(source));

    }

    @Test
    void shouldRejectNullCount() {
        Map<CarType, Integer> source = new HashMap<>();
        source.put(CarType.SUV, null);
        assertThrows(NullPointerException.class, () -> new Fleet(source));
    }

    @Test
    void shouldRejectNullCarType() {
        Map<CarType, Integer> source = new HashMap<>();
        source.put(null, 3);
        assertThrows(NullPointerException.class, () -> new Fleet(source));
    }

    @Test
    void shouldNotChangeWhenSourceMapIsModified() {
        Map<CarType, Integer> source = new HashMap<>();
        source.put(CarType.SUV, 2);
        Fleet fleet = new Fleet(source);

        source.put(CarType.SUV, 100);

        assertEquals(2, fleet.capacityOf(CarType.SUV));
    }


}
