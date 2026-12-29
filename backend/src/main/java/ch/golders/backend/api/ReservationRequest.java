package ch.golders.backend.api;

import java.time.LocalDateTime;

public record ReservationRequest(
        String vehicleId,
        LocalDateTime startDateTime,
        LocalDateTime endDateTime) {
}
