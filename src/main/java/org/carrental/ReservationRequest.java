package org.carrental;

import java.time.ZonedDateTime;
import java.util.Objects;

public record ReservationRequest(CarType type, ZonedDateTime start, int days) {
    public ReservationRequest {
        Objects.requireNonNull(type, "Type must not be null");
        Objects.requireNonNull(start, "Start must not be null");

        if(days <= 0) {
            throw new IllegalArgumentException("Days must be at least 1");
        }
    }


}
