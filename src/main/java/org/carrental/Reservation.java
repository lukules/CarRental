package org.carrental;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record Reservation (UUID id, CarType type, Instant start, Instant end) {

    public Reservation {
        Objects.requireNonNull(id, "ID must not be null");
        Objects.requireNonNull(type, "Type must not be null");
        Objects.requireNonNull(start, "Start must not be null");
        Objects.requireNonNull(end, "end must not be null");

        if(!start.isBefore(end)) {
            throw new IllegalArgumentException("Start date must be before end date");
        }
    }

    public boolean overlaps(Instant startDate, Instant endDate) {
        return start.isBefore(endDate) && startDate.isBefore(end);
    }


}
