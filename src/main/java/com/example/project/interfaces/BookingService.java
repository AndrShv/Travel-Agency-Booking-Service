package com.example.project.interfaces;



import com.example.project.dto.BookingDto;
import com.example.project.entity.Booking;
import com.example.project.enums.BookingStatus;

import java.util.List;
import java.util.UUID;

public interface BookingService {
    List<BookingDto> getAllBookings();

    BookingDto getBookingById(UUID id);

    BookingDto createBooking(BookingDto bookingDto);

    void updateBookingStatus(UUID bookingId, String status);

    List<BookingDto> getAllCustomBookings();

    List<Booking> getCustomBookings();

    void addTourToUserCart(UUID userId, UUID tourId, int peopleCount);

    BookingDto updateBooking(UUID id, BookingDto bookingDto);

    BookingDto updateBookingStatus(UUID id, BookingStatus status);

    void cancelBooking(UUID id);

    void deleteBooking(UUID id);

}

