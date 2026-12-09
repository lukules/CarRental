package org.carrental;

public class ReservationResult {
    private final ReservationStatus status;
    private final Reservation reservation;
    private final String reason;

    private ReservationResult(ReservationStatus status, Reservation reservation, String reason) {
        this.status = status;
        this.reservation = reservation;
        this.reason = reason;
    }

    public static ReservationResult confirmed(Reservation reservation) {
        if(reservation == null) {
            throw new IllegalArgumentException("Reservation must not be null");
        }
        return new ReservationResult(ReservationStatus.CONFIRMED, reservation, null);
    }

    public static ReservationResult rejected(String reason) {
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("Reason must not be empty");
        }
        return new ReservationResult(ReservationStatus.REJECTED, null, reason);
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public Reservation getReservation() {
        return reservation;
    }
    public String getReason() {
        return reason;
    }

    public boolean isConfirmed() {
        return status == ReservationStatus.CONFIRMED;
    }

    @Override
    public String toString() {
        return status == ReservationStatus.CONFIRMED ? "CONFIRMED " + reservation : "REJECTED (" + reason + ")";
    }



}
