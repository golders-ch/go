package ch.golders.backend.api;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Request body for creating a new reservation.")
public record ReservationRequest(
                String vehicleId,
                LocalDateTime startDateTime,
                LocalDateTime endDateTime) {
}
