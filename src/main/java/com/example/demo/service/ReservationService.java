package com.example.demo.service;

import com.example.demo.dto.ReservationRequest;
import com.example.demo.dto.ReservationResponse;
import com.example.demo.entity.Reservation;
import com.example.demo.entity.ReservationStatus;
import com.example.demo.entity.Resource;
import com.example.demo.entity.User;
import com.example.demo.repository.ReservationRepository;
import com.example.demo.repository.ResourceRepository;
import com.example.demo.repository.UserRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final ResourceRepository resourceRepository;
    private final UserRepository userRepository;

    public ReservationService(
            ReservationRepository reservationRepository,
            ResourceRepository resourceRepository,
            UserRepository userRepository) {

        this.reservationRepository = reservationRepository;
        this.resourceRepository = resourceRepository;
        this.userRepository = userRepository;
    }

    // =========================================================
    // CREATE RESERVATION
    // =========================================================

    public ReservationResponse createReservation(
            ReservationRequest request,
            String username) {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        Resource resource = resourceRepository
                .findById(request.getResourceId())
                .orElseThrow(() ->
                        new RuntimeException("Resource not found"));

        // Validate reservation time
        if (request.getStartTime() == null ||
                request.getEndTime() == null) {

            throw new RuntimeException(
                    "Start time and end time are required");
        }

        if (!request.getStartTime()
                .isBefore(request.getEndTime())) {

            throw new RuntimeException(
                    "Start time must be before end time");
        }

        Reservation reservation = new Reservation();

        reservation.setUser(user);
        reservation.setResource(resource);
        reservation.setPrice(request.getPrice());
        reservation.setStartTime(request.getStartTime());
        reservation.setEndTime(request.getEndTime());
        reservation.setStatus(ReservationStatus.PENDING);

        Reservation saved =
                reservationRepository.save(reservation);

        return toResponse(saved);
    }

    // =========================================================
    // GET ALL RESERVATIONS - ADMIN
    // =========================================================

    public List<ReservationResponse> getAllReservations() {

        return reservationRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // =========================================================
    // GET USER RESERVATIONS
    // =========================================================

    public List<ReservationResponse> getUserReservations(
            String username) {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        return reservationRepository
                .findByUserId(user.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // =========================================================
    // GET RESERVATION BY ID
    // ADMIN CAN ACCESS ANY RESERVATION
    // USER CAN ACCESS ONLY THEIR OWN
    // =========================================================

    public ReservationResponse getReservationById(
            Long id,
            String username,
            boolean isAdmin) {

        Reservation reservation =
                reservationRepository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Reservation not found"));

        // ADMIN can access any reservation
        if (isAdmin) {
            return toResponse(reservation);
        }

        // Normal USER
        User user = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        // USER can access only their own reservation
        if (!reservation.getUser().getId()
                .equals(user.getId())) {

            throw new RuntimeException(
                    "You are not allowed to access this reservation");
        }

        return toResponse(reservation);
    }

    // =========================================================
    // UPDATE RESERVATION
    // =========================================================

    public ReservationResponse updateReservation(
            Long id,
            ReservationRequest request,
            String username) {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        Reservation reservation =
                reservationRepository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Reservation not found"));

        // Only reservation owner can update
        if (!reservation.getUser().getId()
                .equals(user.getId())) {

            throw new RuntimeException(
                    "You are not allowed to update this reservation");
        }

        // Validate reservation time
        if (request.getStartTime() == null ||
                request.getEndTime() == null) {

            throw new RuntimeException(
                    "Start time and end time are required");
        }

        if (!request.getStartTime()
                .isBefore(request.getEndTime())) {

            throw new RuntimeException(
                    "Start time must be before end time");
        }

        Resource resource =
                resourceRepository
                        .findById(request.getResourceId())
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Resource not found"));

        reservation.setResource(resource);
        reservation.setPrice(request.getPrice());
        reservation.setStartTime(request.getStartTime());
        reservation.setEndTime(request.getEndTime());

        Reservation updated =
                reservationRepository.save(reservation);

        return toResponse(updated);
    }

    // =========================================================
    // DELETE RESERVATION
    // =========================================================

    public void deleteReservation(
            Long id,
            String username) {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        Reservation reservation =
                reservationRepository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Reservation not found"));

        // Only reservation owner can delete
        if (!reservation.getUser().getId()
                .equals(user.getId())) {

            throw new RuntimeException(
                    "You are not allowed to delete this reservation");
        }

        reservationRepository.delete(reservation);
    }

    // =========================================================
    // UPDATE RESERVATION STATUS - ADMIN
    // =========================================================

    public ReservationResponse updateReservationStatus(
            Long id,
            ReservationStatus newStatus) {

        Reservation reservation =
                reservationRepository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Reservation not found"));

        reservation.setStatus(newStatus);

        Reservation updated =
                reservationRepository.save(reservation);

        return toResponse(updated);
    }

    // =========================================================
    // FILTER RESERVATIONS - ADMIN
    // =========================================================

    public List<ReservationResponse> filterReservations(
            ReservationStatus status,
            BigDecimal minPrice,
            BigDecimal maxPrice) {

        List<Reservation> reservations;

        if (status != null &&
                minPrice != null &&
                maxPrice != null) {

            reservations = reservationRepository
                    .findByStatusAndPriceBetween(
                            status,
                            minPrice,
                            maxPrice);

        } else if (status != null &&
                minPrice != null) {

            reservations = reservationRepository
                    .findByStatusAndPriceGreaterThanEqual(
                            status,
                            minPrice);

        } else if (status != null &&
                maxPrice != null) {

            reservations = reservationRepository
                    .findByStatusAndPriceLessThanEqual(
                            status,
                            maxPrice);

        } else if (status != null) {

            reservations = reservationRepository
                    .findByStatus(status);

        } else if (minPrice != null &&
                maxPrice != null) {

            reservations = reservationRepository
                    .findByPriceBetween(
                            minPrice,
                            maxPrice);

        } else if (minPrice != null) {

            reservations = reservationRepository
                    .findByPriceGreaterThanEqual(minPrice);

        } else if (maxPrice != null) {

            reservations = reservationRepository
                    .findByPriceLessThanEqual(maxPrice);

        } else {

            reservations = reservationRepository.findAll();
        }

        return reservations.stream()
                .map(this::toResponse)
                .toList();
    }

    // =========================================================
    // FILTER RESERVATIONS - USER
    // =========================================================

    public List<ReservationResponse> filterUserReservations(
            String username,
            ReservationStatus status,
            BigDecimal minPrice,
            BigDecimal maxPrice) {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        List<Reservation> reservations;

        if (status != null &&
                minPrice != null &&
                maxPrice != null) {

            reservations = reservationRepository
                    .findByStatusAndPriceBetween(
                            status,
                            minPrice,
                            maxPrice);

        } else if (status != null &&
                minPrice != null) {

            reservations = reservationRepository
                    .findByStatusAndPriceGreaterThanEqual(
                            status,
                            minPrice);

        } else if (status != null &&
                maxPrice != null) {

            reservations = reservationRepository
                    .findByStatusAndPriceLessThanEqual(
                            status,
                            maxPrice);

        } else if (status != null) {

            reservations = reservationRepository
                    .findByStatus(status);

        } else if (minPrice != null &&
                maxPrice != null) {

            reservations = reservationRepository
                    .findByPriceBetween(
                            minPrice,
                            maxPrice);

        } else if (minPrice != null) {

            reservations = reservationRepository
                    .findByPriceGreaterThanEqual(minPrice);

        } else if (maxPrice != null) {

            reservations = reservationRepository
                    .findByPriceLessThanEqual(maxPrice);

        } else {

            reservations = reservationRepository.findAll();
        }

        return reservations.stream()
                .filter(reservation ->
                        reservation.getUser().getId()
                                .equals(user.getId()))
                .map(this::toResponse)
                .toList();
    }

    // =========================================================
    // PAGINATION + SORTING - ADMIN
    // =========================================================

    public Page<ReservationResponse> getPaginatedReservations(
            int page,
            int size,
            String sortBy,
            String direction) {

        Sort sort = Sort.by(
                Sort.Direction.fromString(direction),
                sortBy);

        Pageable pageable =
                PageRequest.of(page, size, sort);

        return reservationRepository
                .findAll(pageable)
                .map(this::toResponse);
    }

    // =========================================================
    // PAGINATION + SORTING - USER
    // =========================================================

    public Page<ReservationResponse> getPaginatedUserReservations(
            String username,
            int page,
            int size,
            String sortBy,
            String direction) {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        Sort sort = Sort.by(
                Sort.Direction.fromString(direction),
                sortBy);

        Pageable pageable =
                PageRequest.of(page, size, sort);

        return reservationRepository
                .findByUserId(
                        user.getId(),
                        pageable)
                .map(this::toResponse);
    }

    // =========================================================
    // PAGINATION + FILTERS - ADMIN
    // =========================================================

    public Page<ReservationResponse> getReservationsWithFilters(
            ReservationStatus status,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            int page,
            int size,
            String sortBy,
            String direction) {

        Sort sort = Sort.by(
                Sort.Direction.fromString(direction),
                sortBy);

        Pageable pageable =
                PageRequest.of(
                        page,
                        size,
                        sort);

        Specification<Reservation> specification =
                (root, query, criteriaBuilder) -> {

                    var predicates =
                            criteriaBuilder.conjunction();

                    if (status != null) {

                        predicates =
                                criteriaBuilder.and(
                                        predicates,
                                        criteriaBuilder.equal(
                                                root.get("status"),
                                                status));
                    }

                    if (minPrice != null) {

                        predicates =
                                criteriaBuilder.and(
                                        predicates,
                                        criteriaBuilder
                                                .greaterThanOrEqualTo(
                                                        root.get("price"),
                                                        minPrice));
                    }

                    if (maxPrice != null) {

                        predicates =
                                criteriaBuilder.and(
                                        predicates,
                                        criteriaBuilder
                                                .lessThanOrEqualTo(
                                                        root.get("price"),
                                                        maxPrice));
                    }

                    return predicates;
                };

        return reservationRepository
                .findAll(specification, pageable)
                .map(this::toResponse);
    }

    // =========================================================
    // PAGINATION + FILTERS - USER
    // =========================================================

    public Page<ReservationResponse> getUserReservationsWithFilters(
            String username,
            ReservationStatus status,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            int page,
            int size,
            String sortBy,
            String direction) {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        Sort sort = Sort.by(
                Sort.Direction.fromString(direction),
                sortBy);

        Pageable pageable =
                PageRequest.of(
                        page,
                        size,
                        sort);

        Specification<Reservation> specification =
                (root, query, criteriaBuilder) -> {

                    var predicates =
                            criteriaBuilder.conjunction();

                    // USER can see only own reservations
                    predicates =
                            criteriaBuilder.and(
                                    predicates,
                                    criteriaBuilder.equal(
                                            root.get("user").get("id"),
                                            user.getId()));

                    if (status != null) {

                        predicates =
                                criteriaBuilder.and(
                                        predicates,
                                        criteriaBuilder.equal(
                                                root.get("status"),
                                                status));
                    }

                    if (minPrice != null) {

                        predicates =
                                criteriaBuilder.and(
                                        predicates,
                                        criteriaBuilder
                                                .greaterThanOrEqualTo(
                                                        root.get("price"),
                                                        minPrice));
                    }

                    if (maxPrice != null) {

                        predicates =
                                criteriaBuilder.and(
                                        predicates,
                                        criteriaBuilder
                                                .lessThanOrEqualTo(
                                                        root.get("price"),
                                                        maxPrice));
                    }

                    return predicates;
                };

        return reservationRepository
                .findAll(specification, pageable)
                .map(this::toResponse);
    }

    // =========================================================
    // CONVERT ENTITY TO RESPONSE
    // =========================================================

    private ReservationResponse toResponse(
            Reservation reservation) {

        ReservationResponse response =
                new ReservationResponse();

        response.setId(reservation.getId());

        response.setUserId(
                reservation.getUser().getId());

        response.setUsername(
                reservation.getUser().getUsername());

        response.setResourceId(
                reservation.getResource().getId());

        response.setResourceName(
                reservation.getResource().getName());

        response.setPrice(
                reservation.getPrice());

        response.setStatus(
                reservation.getStatus());

        response.setStartTime(
                reservation.getStartTime());

        response.setEndTime(
                reservation.getEndTime());

        return response;
    }
}