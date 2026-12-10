package com.shopcore.inventory.service;

public record ReservationResult(Status status, String reason) {
    public enum Status { RESERVED, FAILED, ALREADY_PROCESSED }

    public static ReservationResult reserved() {
        return new ReservationResult(Status.RESERVED, null);
    }

    public static ReservationResult failed(String reason) {
        return new ReservationResult(Status.FAILED, reason);
    }

    public static ReservationResult alreadyProcessed() {
        return new ReservationResult(Status.ALREADY_PROCESSED, null);
    }
}