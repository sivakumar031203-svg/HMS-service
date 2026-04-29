package com.hms.dto.request;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BookAppointmentRequest {

    @NotNull(message = "Slot ID is required")
    private Long slotId;

    @Size(max = 1000, message = "Symptoms cannot exceed 1000 characters")
    private String symptoms;
}
