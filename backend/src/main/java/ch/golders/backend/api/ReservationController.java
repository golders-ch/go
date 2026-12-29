package ch.golders.backend.api;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.tags.Tag;

import ch.golders.backend.application.ReservationService;
import ch.golders.backend.domain.Reservation;
import ch.golders.backend.domain.ReservationStatus;
import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/reservations")
@Tag(name = "Reservations", description = "Manage vehicle reservations.")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @Operation(summary = "Create a new reservation for a vehicle", description = "Creates a new reservation for a vehicle by providing the employee ID and reservation details.")
    @PostMapping
    public ResponseEntity<ReservationResponse> createReservation(@RequestParam String employeeId,
            @RequestBody ReservationRequest request) {
        Reservation reservation = reservationService.createReservation(employeeId, request.vehicleId(),
                request.startDateTime(), request.endDateTime());
        return ResponseEntity.status(HttpStatus.CREATED).body(ReservationResponse.from(reservation));
    }

    @Operation(summary = "Get a reservation by ID", description = "Retrieves a reservation by its unique identifier.")
    @GetMapping("/{id}")
    public ReservationResponse getReservation(@PathVariable String id) {
        return ReservationResponse.from(reservationService.findReservation(id));
    }

    @Operation(summary = "Get reservations for an employee", description = "Retrieves all reservations for a specific employee.")
    @GetMapping
    public List<ReservationResponse> getReservations(@RequestParam String employeeId) {
        return reservationService.findReservationsByEmployee(employeeId).stream()
                .map(ReservationResponse::from).toList();
    }

    @Operation(summary = "Confirm a reservation", description = "Confirms a reservation by its unique identifier.")
    @PatchMapping("/{id}/confirm")
    public ReservationResponse confirmReservation(@PathVariable String id) {
        Reservation reservation = reservationService.findReservation(id);
        reservationService.confirm(reservation);
        return ReservationResponse.from(reservation);
    }

    @Operation(summary = "Cancel a reservation", description = "Cancels a reservation by its unique identifier.")
    @PatchMapping("/{id}/cancel")
    public ReservationResponse cancelReservation(@PathVariable String id) {
        Reservation reservation = reservationService.findReservation(id);
        reservationService.cancel(reservation);
        return ReservationResponse.from(reservation);
    }

    @Operation(summary = "Mark a reservation as picked up", description = "Marks a reservation as picked up by its unique identifier.")
    @PatchMapping("/{id}/pickup")
    public ReservationResponse pickUp(@PathVariable String id) {
        Reservation reservation = reservationService.findReservation(id);
        reservationService.activate(reservation);
        return ReservationResponse.from(reservation);
    }

    @Operation(summary = "Return a reserved vehicle", description = "Returns a reserved vehicle by its unique identifier.")
    @PatchMapping("/{id}/return")
    public ReservationResponse returnVehicle(@PathVariable String id) {
        Reservation reservation = reservationService.findReservation(id);
        reservationService.complete(reservation);
        return ReservationResponse.from(reservation);
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<String> notFound(NoSuchElementException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(exception.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> badRequest(IllegalArgumentException exception) {
        return ResponseEntity.badRequest().body(exception.getMessage());
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<String> conflict(IllegalStateException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(exception.getMessage());
    }

    public record ReservationResponse(String id, String reservationNumber,
            LocalDateTime startDateTime, LocalDateTime endDateTime, ReservationStatus status,
            String vehicleId, String employeeId) {
        static ReservationResponse from(Reservation reservation) {
            return new ReservationResponse(reservation.getId(), reservation.getReservationNumber(),
                    reservation.getStartDateTime(), reservation.getEndDateTime(), reservation.getStatus(),
                    reservation.getVehicle().getId(), reservation.getEmployee().getEntraId());
        }
    }
}
