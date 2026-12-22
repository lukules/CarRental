package org.carrental;

import java.util.Objects;

public sealed interface ReservationResult {
    record Confirmed(Reservation reservation) implements ReservationResult {
        public Confirmed {
            Objects.requireNonNull(reservation, "Reservation must not be null");
        }
    }

    record Rejected(CarType type, RejectionReason reason) implements ReservationResult {
        public Rejected {
            Objects.requireNonNull(type, "Type must not be null");
            Objects.requireNonNull(reason, "Reason must not be null");
        }
    }
}
