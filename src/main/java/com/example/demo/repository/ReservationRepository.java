package com.example.demo.repository;

import com.example.demo.entity.Reservation;
import com.example.demo.entity.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface ReservationRepository
        extends JpaRepository<Reservation, Long>,
                JpaSpecificationExecutor<Reservation> {

    List<Reservation> findByUserId(Long userId);

    List<Reservation> findByStatus(ReservationStatus status);

    List<Reservation> findByPriceGreaterThanEqual(
            java.math.BigDecimal minPrice);

    List<Reservation> findByPriceLessThanEqual(
            java.math.BigDecimal maxPrice);

    List<Reservation> findByPriceBetween(
            java.math.BigDecimal minPrice,
            java.math.BigDecimal maxPrice);

    List<Reservation> findByStatusAndPriceGreaterThanEqual(
            ReservationStatus status,
            java.math.BigDecimal minPrice);

    List<Reservation> findByStatusAndPriceLessThanEqual(
            ReservationStatus status,
            java.math.BigDecimal maxPrice);

    List<Reservation> findByStatusAndPriceBetween(
            ReservationStatus status,
            java.math.BigDecimal minPrice,
            java.math.BigDecimal maxPrice);

    org.springframework.data.domain.Page<Reservation> findByUserId(
            Long userId,
            org.springframework.data.domain.Pageable pageable);
}