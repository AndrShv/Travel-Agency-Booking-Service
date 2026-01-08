package com.example.project.entity;



import com.example.project.enums.BookingStatus;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "bookings")
@Data
public class Booking {
    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false)
    private UUID tourId;

    @Column(nullable = false)
    private UUID userId;

    @Column(nullable = false)
    private LocalDate bookingDate;

    @Column(nullable = false)
    private int peopleCount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BookingStatus status = BookingStatus.NEW;
}