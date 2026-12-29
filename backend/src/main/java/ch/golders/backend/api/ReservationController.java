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

import ch.golders.backend.application.ReservationService;
import ch.golders.backend.domain.Reservation;
import ch.golders.backend.domain.ReservationStatus;

@RestController
@RequestMapping("/reservations")

public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping
    public ResponseEntity<ReservationResponse> createReservation(@RequestParam String employeeId,
            @RequestBody ReservationRequest request) {
        Reservation reservation = reservationService.createReservation(employeeId, request.vehicleId(),
                request.startDateTime(), request.endDateTime());
        return ResponseEntity.status(HttpStatus.CREATED).body(ReservationResponse.from(reservation));
    }

    @GetMapping("/{id}")
    public ReservationResponse getReservation(@PathVariable String id) {
        return ReservationResponse.from(reservationService.findReservation(id));
    }

    @GetMapping
    public List<ReservationResponse> getReservations(@RequestParam String employeeId) {
        return reservationService.findReservationsByEmployee(employeeId).stream()
                .map(ReservationResponse::from).toList();
    }

    @PatchMapping("/{id}/confirm")
    public ReservationResponse confirmReservation(@PathVariable String id) {
        Reservation reservation = reservationService.findReservation(id);
        reservationService.confirm(reservation);
        return ReservationResponse.from(reservation);
    }

    @PatchMapping("/{id}/cancel")
    public ReservationResponse cancelReservation(@PathVariable String id) {
        Reservation reservation = reservationService.findReservation(id);
        reservationService.cancel(reservation);
        return ReservationResponse.from(reservation);
    }

    @PatchMapping("/{id}/pickup")
    public ReservationResponse pickUp(@PathVariable String id) {
        Reservation reservation = reservationService.findReservation(id);
        reservationService.activate(reservation);
        return ReservationResponse.from(reservation);
    }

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
