package com.example.project.rest;

import com.example.project.dto.BookingDto;
import com.example.project.entity.Booking;
import com.example.project.enums.BookingStatus;
import com.example.project.exceptions.BookingNotFoundException;
import com.example.project.interfaces.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
public class BookingRestController {

    private final BookingService bookingService;

    @GetMapping
    public ResponseEntity<List<BookingDto>> getAllBookings() {
        log.info("GET /api/bookings - Getting all bookings");
        try {
            List<BookingDto> bookings = bookingService.getAllBookings();
            return ResponseEntity.ok(bookings);
        } catch (Exception e) {
            log.error("Error fetching bookings", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookingDto> getBookingById(@PathVariable UUID id) {
        log.info("GET /api/bookings/{} - Getting booking by id", id);
        try {
            BookingDto booking = bookingService.getBookingById(id);
            return ResponseEntity.ok(booking);
        } catch (BookingNotFoundException e) {
            log.warn("Booking not found: {}", id);
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            log.error("Error fetching booking: {}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping
    public ResponseEntity<BookingDto> createBooking(@Valid @RequestBody BookingDto bookingDto) {
        log.info("POST /api/bookings - Creating new booking for user: {}", bookingDto.getUserId());
        try {
            BookingDto created = bookingService.createBooking(bookingDto);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (Exception e) {
            log.error("Error creating booking", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<BookingDto> updateBooking(
            @PathVariable UUID id,
            @Valid @RequestBody BookingDto bookingDto) {
        log.info("PUT /api/bookings/{} - Updating booking", id);
        try {
            BookingDto updated = bookingService.updateBooking(id, bookingDto);
            return ResponseEntity.ok(updated);
        } catch (BookingNotFoundException e) {
            log.warn("Booking not found: {}", id);
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            log.error("Error updating booking: {}", id, e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<BookingDto> updateBookingStatus(
            @PathVariable UUID id,
            @RequestParam String status) {
        log.info("PATCH /api/bookings/{}/status - Updating status to: {}", id, status);
        try {
            BookingStatus bookingStatus = BookingStatus.valueOf(status.toUpperCase());
            BookingDto updated = bookingService.updateBookingStatus(id, bookingStatus);
            return ResponseEntity.ok(updated);
        } catch (BookingNotFoundException e) {
            log.warn("Booking not found: {}", id);
            return ResponseEntity.notFound().build();
        } catch (IllegalArgumentException e) {
            log.error("Invalid booking status: {}", status);
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            log.error("Error updating booking status: {}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<Void> cancelBooking(@PathVariable UUID id) {
        log.info("PATCH /api/bookings/{}/cancel - Cancelling booking", id);
        try {
            bookingService.cancelBooking(id);
            return ResponseEntity.noContent().build();
        } catch (BookingNotFoundException e) {
            log.warn("Booking not found: {}", id);
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            log.error("Error cancelling booking: {}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBooking(@PathVariable UUID id) {
        log.info("DELETE /api/bookings/{} - Deleting booking", id);
        try {
            bookingService.deleteBooking(id);
            return ResponseEntity.noContent().build();
        } catch (BookingNotFoundException e) {
            log.warn("Booking not found: {}", id);
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            log.error("Error deleting booking: {}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/{userId}/cart")
    public ResponseEntity<Void> addTourToCart(
            @PathVariable UUID userId,
            @RequestParam UUID tourId,
            @RequestParam int peopleCount) {
        log.info("POST /api/bookings/{}/cart - Adding tour to cart", userId);
        try {
            bookingService.addTourToUserCart(userId, tourId, peopleCount);
            return ResponseEntity.status(HttpStatus.CREATED).build();
        } catch (Exception e) {
            log.error("Error adding tour to cart for user: {}", userId, e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @GetMapping("/custom/all")
    public ResponseEntity<List<BookingDto>> getAllCustomBookings() {
        log.info("GET /api/bookings/custom/all - Getting all custom bookings");
        try {
            List<BookingDto> bookings = bookingService.getAllCustomBookings();
            return ResponseEntity.ok(bookings);
        } catch (Exception e) {
            log.error("Error fetching custom bookings", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/custom/entities")
    public ResponseEntity<List<Booking>> getCustomBookings() {
        log.info("GET /api/bookings/custom/entities - Getting custom booking entities");
        try {
            List<Booking> bookings = bookingService.getCustomBookings();
            return ResponseEntity.ok(bookings);
        } catch (Exception e) {
            log.error("Error fetching custom booking entities", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @ExceptionHandler(BookingNotFoundException.class)
    public ResponseEntity<String> handleBookingNotFound(BookingNotFoundException e) {
        log.error("BookingNotFoundException: {}", e.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleGeneralException(Exception e) {
        log.error("Unexpected error", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("An unexpected error occurred");
    }
}