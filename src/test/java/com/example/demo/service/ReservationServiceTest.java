package com.example.demo.service;

import com.example.demo.entity.Reservation;
import com.example.demo.entity.User;
import com.example.demo.repository.ReservationRepository;
import com.example.demo.repository.ResourceRepository;
import com.example.demo.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private ResourceRepository resourceRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ReservationService reservationService;

    @Test
    void userCannotAccessAnotherUsersReservation() {

        User loggedInUser = new User();
        loggedInUser.setUsername("user");

        User reservationOwner = new User();
        reservationOwner.setUsername("user2");

        Reservation reservation = new Reservation();
        reservation.setUser(reservationOwner);

        when(userRepository.findByUsername("user"))
                .thenReturn(Optional.of(loggedInUser));

        when(reservationRepository.findById(3L))
                .thenReturn(Optional.of(reservation));

        assertThrows(
                RuntimeException.class,
                () -> reservationService.getReservationById(
                        3L,
                        "user",
                        false
                )
        );
    }

    @Test
    void reservationNotFoundThrowsException() {

        when(reservationRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                RuntimeException.class,
                () -> reservationService.getReservationById(
                        999L,
                        "user",
                        false
                )
        );
    }
}