package com.example.demo.controller;

import com.example.demo.dto.ReservationRequest;
import com.example.demo.dto.ReservationResponse;
import com.example.demo.dto.ReservationStatusRequest;
import com.example.demo.entity.ReservationStatus;
import com.example.demo.service.ReservationService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(
            ReservationService reservationService) {

        this.reservationService = reservationService;
    }

    // =========================================================
    // CREATE RESERVATION
    // =========================================================

    @PostMapping
    public ResponseEntity<ReservationResponse> createReservation(
            @Valid @RequestBody ReservationRequest request,
            Authentication authentication) {

        String username = authentication.getName();

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        reservationService.createReservation(
                                request,
                                username
                        )
                );
    }

    // =========================================================
    // GET RESERVATIONS
    // =========================================================

    @GetMapping
    public ResponseEntity<Page<ReservationResponse>> getReservations(
            @RequestParam(required = false)
            ReservationStatus status,

            @RequestParam(required = false)
            BigDecimal minPrice,

            @RequestParam(required = false)
            BigDecimal maxPrice,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size,

            @RequestParam(defaultValue = "id")
            String sortBy,

            @RequestParam(defaultValue = "asc")
            String direction,

            Authentication authentication) {

        if (page < 0) {
            throw new RuntimeException(
                    "Page must be 0 or greater");
        }

        if (size < 1) {
            throw new RuntimeException(
                    "Size must be greater than 0");
        }

        if (!direction.equalsIgnoreCase("asc")
                && !direction.equalsIgnoreCase("desc")) {

            throw new RuntimeException(
                    "Direction must be asc or desc");
        }

        boolean isAdmin =
                authentication.getAuthorities()
                        .stream()
                        .anyMatch(authority ->
                                authority.getAuthority()
                                        .equals("ROLE_ADMIN"));

        // ADMIN
        if (isAdmin) {

            return ResponseEntity.ok(
                    reservationService
                            .getReservationsWithFilters(
                                    status,
                                    minPrice,
                                    maxPrice,
                                    page,
                                    size,
                                    sortBy,
                                    direction
                            )
            );
        }

        // USER
        String username = authentication.getName();

        return ResponseEntity.ok(
                reservationService
                        .getUserReservationsWithFilters(
                                username,
                                status,
                                minPrice,
                                maxPrice,
                                page,
                                size,
                                sortBy,
                                direction
                        )
        );
    }

    // =========================================================
    // GET RESERVATION BY ID
    // =========================================================

    @GetMapping("/{id}")
    public ResponseEntity<ReservationResponse> getReservationById(
            @PathVariable Long id,
            Authentication authentication) {

        String username = authentication.getName();

        boolean isAdmin =
                authentication.getAuthorities()
                        .stream()
                        .anyMatch(authority ->
                                authority.getAuthority()
                                        .equals("ROLE_ADMIN"));

        return ResponseEntity.ok(
                reservationService.getReservationById(
                        id,
                        username,
                        isAdmin
                )
        );
    }

    // =========================================================
    // UPDATE RESERVATION
    // =========================================================

    @PutMapping("/{id}")
    public ResponseEntity<ReservationResponse> updateReservation(
            @PathVariable Long id,
            @Valid @RequestBody ReservationRequest request,
            Authentication authentication) {

        String username = authentication.getName();

        return ResponseEntity.ok(
                reservationService.updateReservation(
                        id,
                        request,
                        username
                )
        );
    }

    // =========================================================
    // DELETE RESERVATION
    // =========================================================

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReservation(
            @PathVariable Long id,
            Authentication authentication) {

        String username = authentication.getName();

        reservationService.deleteReservation(
                id,
                username
        );

        return ResponseEntity.noContent().build();
    }

    // =========================================================
    // UPDATE RESERVATION STATUS - ADMIN
    // =========================================================

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/status")
    public ResponseEntity<ReservationResponse>
    updateReservationStatus(
            @PathVariable Long id,
            @Valid @RequestBody
            ReservationStatusRequest request) {

        return ResponseEntity.ok(
                reservationService.updateReservationStatus(
                        id,
                        request.getStatus()
                )
        );
    }
}