package com.example.project.dto;


import com.example.project.enums.BookingStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;


@Data
public class BookingDto {
    private String id;
    @NotNull(message = "User ID is required")
    private String userId;

    private String userName;

    @NotNull(message = "Tour ID is required")
    private String tourId;

    @Min(value = 1, message = "At least one person must be included")
    private int peopleCount;

    private String tourName;

    private LocalDate bookingDate;


    private String details;

    @NotNull(message = "Status is required")
    private BookingStatus status;
}

