package com.example.demo.dto;

import com.example.demo.entity.ReservationStatus;
import jakarta.validation.constraints.NotNull;

public class ReservationStatusRequest {

    @NotNull(message = "Status is required")
    private ReservationStatus status;

    public ReservationStatusRequest() {
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public void setStatus(ReservationStatus status) {
        this.status = status;
    }
}