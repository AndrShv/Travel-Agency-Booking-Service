package com.example.project.service;

import com.example.project.dto.BookingDto;
import com.example.project.entity.Booking;
import com.example.project.entity.TourCacheModel;
import com.example.project.entity.UserCacheModel;
import com.example.project.enums.BookingStatus;
import com.example.project.event.TourBookingCreatingEvent;
import com.example.project.event.TourBookingCreatingResponseEvent;
import com.example.project.exceptions.BookingNotFoundException;
import com.example.project.exceptions.TourNotFoundException;
import com.example.project.exceptions.UserNotFoundException;
import com.example.project.interfaces.BookingService;
import com.example.project.mappers.BookingMapper;
import com.example.project.repository.BookingRepository;
import com.example.project.event.AuthBookingResponseEvent;
import com.example.project.event.BookingAuthEvent;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final UserCacheServiceImpl userCacheService;
    private final BookingMapper bookingMapper;
    private final TourCacheServiceImpl tourCacheService;
    private final BookingToAuthProducer bookingToAuthProducer;
    private final BookingToTourProducer bookingToTourProducer;

    @Override
    public List<BookingDto> getAllBookings() {
        return bookingRepository.findAll().stream()
                .map(booking -> {
                    BookingDto dto = bookingMapper.toDto(booking);

                    userCacheService.findById(booking.getUserId())
                            .ifPresent(user -> dto.setUserName(user.getUsername()));

                    tourCacheService.findById(booking.getTourId())
                            .ifPresent(tour -> dto.setTourName(tour.getName()));

                    dto.setDetails("People: " + booking.getPeopleCount());
                    return dto;
                })
                .toList();
    }

    @Override
    public BookingDto getBookingById(UUID id) {
        return bookingRepository.findById(id)
                .map(bookingMapper::toDto)
                .orElseThrow(() -> new BookingNotFoundException("Бронирование не найдено"));
    }

    @Override
    @Transactional
    public BookingDto createBooking(BookingDto bookingDto) {
        UUID userId = UUID.fromString(bookingDto.getUserId());
        UUID tourId = UUID.fromString(bookingDto.getTourId());

        UserCacheModel user = userCacheService.findById(userId).orElse(null);

        if (user == null) {
            BookingAuthEvent request = new BookingAuthEvent();
            request.setUserId(userId);
            request.setCorrelationId(UUID.randomUUID().toString());

            AuthBookingResponseEvent response = bookingToAuthProducer.checkUserInAuth(request);

            if (!response.isExists()) {
                throw new UserNotFoundException("Пользователь не найден в Auth сервисе");
            }

            user = new UserCacheModel();
            user.setUserId(response.getUserId());
            user.setUsername(response.getUsername());
            user.setEmail(response.getEmail());
            userCacheService.save(user);
        }

       TourCacheModel tour= tourCacheService.findById(tourId).orElse(null);

        if (tour == null) {
            TourBookingCreatingEvent request = new TourBookingCreatingEvent();
            request.setTourId(tourId);
            request.setCorrelationId(UUID.randomUUID().toString());

            TourBookingCreatingResponseEvent response = bookingToTourProducer.checkTourInTour(request);

            if (response == null) {
                throw new TourNotFoundException("Tour сервис не ответил");
            }

            if (!response.isExists()) {
                throw new TourNotFoundException("Тур не найден в Tour сервисе");
            }

            tour = new TourCacheModel();
            tour.setTourId(response.getTourId());
            tour.setName(response.getName());
            tour.setTourType(response.getTourType());
            tour.setTransferType(response.getTransferType());
            tour.setHotelType(response.getHotelType());
            tour.setPrice(response.getPrice());
            tourCacheService.save(tour);

        }
        Booking booking = new Booking();
        booking.setUserId(userId);
        booking.setTourId(tourId);
        booking.setPeopleCount(bookingDto.getPeopleCount());
        booking.setBookingDate(LocalDate.now());
        booking.setStatus(BookingStatus.NEW);

        Booking saved = bookingRepository.save(booking);

        BookingDto dto = bookingMapper.toDto(saved);
        dto.setUserName(user.getUsername());
        dto.setTourName(tour.getName());
        dto.setDetails("People: " + saved.getPeopleCount());

        return dto;
    }

    @Override
    public void updateBookingStatus(UUID bookingId, String status) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException("Бронирование не найдено"));

        booking.setStatus(BookingStatus.valueOf(status));
        bookingRepository.save(booking);
    }

    @Override
    public List<BookingDto> getAllCustomBookings() {
        return getAllBookings();
    }

    @Override
    public List<Booking> getCustomBookings() {
        return bookingRepository.findAll();
    }

    @Override
    public void addTourToUserCart(UUID userId, UUID tourId, int peopleCount) {
        // Проверяем пользователя через кэш или RPC
        UserCacheModel user = userCacheService.findById(userId).orElse(null);

        if (user == null) {
            BookingAuthEvent request = new BookingAuthEvent();
            request.setUserId(userId);
            request.setCorrelationId(UUID.randomUUID().toString());

            AuthBookingResponseEvent response = bookingToAuthProducer.checkUserInAuth(request);

            if (!response.isExists()) {
                throw new UserNotFoundException("Пользователь не найден в Auth сервисе");
            }

            user = new UserCacheModel();
            user.setUserId(response.getUserId());
            user.setUsername(response.getUsername());
            user.setEmail(response.getEmail());
            userCacheService.save(user);
        }

        var tour = tourCacheService.findById(tourId)
                .orElseThrow(() -> new TourNotFoundException("Тур не найден"));

        Booking booking = new Booking();
        booking.setUserId(user.getUserId());
        booking.setTourId(tourId);
        booking.setPeopleCount(peopleCount);
        booking.setStatus(BookingStatus.NEW);

        bookingRepository.save(booking);
    }

    @Override
    public BookingDto updateBooking(UUID id, BookingDto bookingDto) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new BookingNotFoundException("Бронирование не найдено"));

        booking.setTourId(UUID.fromString(bookingDto.getTourId()));
        booking.setUserId(UUID.fromString(bookingDto.getUserId()));
        booking.setPeopleCount(bookingDto.getPeopleCount());
        booking.setStatus(bookingDto.getStatus());

        return bookingMapper.toDto(bookingRepository.save(booking));
    }

    @Override
    public BookingDto updateBookingStatus(UUID id, BookingStatus status) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new BookingNotFoundException("Бронирование не найдено"));

        booking.setStatus(status);
        return bookingMapper.toDto(bookingRepository.save(booking));
    }

    @Override
    public void cancelBooking(UUID id) {
        updateBookingStatus(id, BookingStatus.CANCELLED);
    }

    @Override
    public void deleteBooking(UUID id) {
        if (!bookingRepository.existsById(id)) {
            throw new BookingNotFoundException("Бронирование не найдено");
        }
        bookingRepository.deleteById(id);
    }
}
