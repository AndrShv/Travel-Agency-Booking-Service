package com.example.project.service;


import com.example.project.dto.BookingDto;
import com.example.project.entity.Booking;
import com.example.project.enums.BookingStatus;
import com.example.project.exceptions.BookingNotFoundException;
import com.example.project.interfaces.BookingService;
import com.example.project.mappers.BookingMapper;
import com.example.project.repository.BookingRepository;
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
    private final UserRepository userRepository;
    private final BookingMapper bookingMapper;
    private final TourRepository tourRepository;

    @Override
    public List<BookingDto> getAllBookings() {
        log.info("Попытка получить все бронирования");
        List<BookingDto> bookings = bookingRepository.findAll().stream()
                .map(booking -> {
                    BookingDto dto = bookingMapper.toDto(booking);

                    userRepository.findById(booking.getUserId()).ifPresent(user -> {
                        dto.setUserName(user.getUsername());
                    });
                    tourRepository.findById(booking.getTourId()).ifPresent(tour -> {
                        dto.setTourName(tour.getName());
                    });
                    dto.setDetails("People: " + booking.getPeopleCount());

                    return dto;
                })
                .toList();
        log.info("✅ Успешно получено {} бронирований", bookings.size());
        return bookings;
    }

    @Override
    public BookingDto getBookingById(UUID id) {
        log.info("Попытка получить бронирование по ID: {}", id);
        BookingDto bookingDto = bookingRepository.findById(id)
                .map(bookingMapper::toDto)
                .orElseThrow(() -> {
                    log.warn("Бронирование с ID: {} не найдено", id);
                    return new BookingNotFoundException("Бронирование с ID: " + id + " не найдено.");
                });
        log.info("✅ Успешно получено бронирование: ID={}, Status={}", id, bookingDto.getStatus());
        return bookingDto;
    }

    @Override
    @Transactional
    public BookingDto createBooking(BookingDto bookingDto) {
        log.info("Попытка создать новое бронирование для пользователя ID: {} и тура ID: {}, People: {}",
                bookingDto.getUserId(), bookingDto.getTourId(), bookingDto.getPeopleCount());

        UUID userId = UUID.fromString(bookingDto.getUserId());
        UUID tourId = UUID.fromString(bookingDto.getTourId());

        User user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    log.warn("Пользователь с ID: {} не найден при создании бронирования", userId);
                    return new UserNotFoundException("Пользователь с ID: " + userId + " не найден.");
                });
        Tour tour = tourRepository.findById(tourId)
                .orElseThrow(() -> {
                    log.warn("Тур с ID: {} не найден при создании бронирования", tourId);
                    return new TourNotFoundException("Тур с ID: " + tourId + " не найден.");
                });

        Booking booking = new Booking();
        booking.setUserId(user.getId());
        booking.setTourId(tour.getId());
        booking.setPeopleCount(bookingDto.getPeopleCount());
        booking.setBookingDate(LocalDate.now());
        booking.setStatus(BookingStatus.NEW);

        Booking saved = bookingRepository.save(booking);

        BookingDto resultDto = bookingMapper.toDto(saved);
        resultDto.setUserName(user.getUsername());
        resultDto.setTourName(tour.getName());
        resultDto.setDetails("People: " + saved.getPeopleCount());

        log.info("✅ Бронирование успешно создано: ID={}, User={}, Tour={}",
                saved.getId(), user.getUsername(), tour.getName());
        return resultDto;
    }

    @Override
    public List<BookingDto> getAllCustomBookings() {
        log.info("Попытка получить все кастомные бронирования (перенаправление на getAllBookings)");
        return getAllBookings();
    }

    @Override
    public void updateBookingStatus(UUID bookingId, String status) {
        log.info("Попытка обновить статус бронирования ID: {} на {}", bookingId, status);
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> {
                    log.warn("Бронирование с ID: {} не найдено для обновления статуса", bookingId);
                    return new BookingNotFoundException("Бронирование с ID: " + bookingId + " не найдено.");
                });

        try {
            BookingStatus newStatus = BookingStatus.valueOf(status);
            booking.setStatus(newStatus);
            bookingRepository.save(booking);
            log.info("✅ Статус бронирования ID: {} успешно обновлен на {}", bookingId, newStatus);
        } catch (IllegalArgumentException e) {
            log.error("Неверный статус бронирования: {} для ID: {}", status, bookingId, e);
            throw new IllegalArgumentException("Неверный статус бронирования: " + status);
        }
    }

    @Override
    public List<Booking> getCustomBookings() {
        log.info("Попытка получить список кастомных бронирований (сущностей)");
        List<Booking> bookings = bookingRepository.findAll();
        log.info("✅ Успешно получено {} кастомных бронирований (сущностей)", bookings.size());
        return bookings;
    }

    @Override
    public void addTourToUserCart(UUID userId, UUID tourId, int peopleCount) {
        log.info("Попытка добавить тур ID: {} в корзину пользователя ID: {}, People: {}",
                tourId, userId, peopleCount);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    log.warn("Пользователь с ID: {} не найден при добавлении в корзину", userId);
                    return new UserNotFoundException("Пользователь с ID: " + userId + " не найден.");
                });
        Tour tour = tourRepository.findById(tourId)
                .orElseThrow(() -> {
                    log.warn("Тур с ID: {} не найден при добавлении в корзину", tourId);
                    return new TourNotFoundException("Тур с ID: " + tourId + " не найден.");
                });

        Booking booking = new Booking();
        booking.setUserId(user.getId());
        booking.setTourId(tour.getId());
        booking.setPeopleCount(peopleCount);
        booking.setStatus(BookingStatus.NEW);

        Booking savedBooking = bookingRepository.save(booking);
        log.info("✅ Тур успешно добавлен в корзину: Booking ID={}, User={}, Tour={}",
                savedBooking.getId(), user.getUsername(), tour.getName());
    }

    @Override
    public BookingDto updateBooking(UUID id, BookingDto bookingDto) {
        log.info("Попытка обновить бронирование ID: {}", id);
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Бронирование с ID: {} не найдено для обновления", id);
                    return new BookingNotFoundException("Бронирование с ID: " + id + " не найдено.");
                });

        booking.setTourId(UUID.fromString(bookingDto.getTourId()));
        booking.setUserId(UUID.fromString(bookingDto.getUserId()));
        booking.setPeopleCount(bookingDto.getPeopleCount());
        booking.setStatus(bookingDto.getStatus());

        BookingDto updatedDto = bookingMapper.toDto(bookingRepository.save(booking));
        log.info("✅ Бронирование ID: {} успешно обновлено. Новый статус: {}", id, updatedDto.getStatus());
        return updatedDto;
    }

    @Override
    public BookingDto updateBookingStatus(UUID id, BookingStatus status) {
        log.info("Попытка обновить статус бронирования ID: {} на {}", id, status);
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Бронирование с ID: {} не найдено для обновления статуса", id);
                    return new BookingNotFoundException("Бронирование с ID: " + id + " не найдено.");
                });
        booking.setStatus(status);
        BookingDto updatedDto = bookingMapper.toDto(bookingRepository.save(booking));
        log.info("✅ Статус бронирования ID: {} успешно обновлен на {}", id, status);
        return updatedDto;
    }

    @Override
    public void cancelBooking(UUID id) {
        log.info("Попытка отменить бронирование ID: {}", id);
        updateBookingStatus(id, BookingStatus.CANCELLED.name());
        log.info("✅ Бронирование ID: {} успешно отменено", id);
    }

    @Override
    public void deleteBooking(UUID id) {
        log.info("Попытка удалить бронирование ID: {}", id);
        if (!bookingRepository.existsById(id)) {
            log.warn("Бронирование с ID: {} не найдено для удаления", id);
            throw new BookingNotFoundException("Бронирование с ID: " + id + " не найдено для удаления.");
        }
        bookingRepository.deleteById(id);
        log.info("✅ Бронирование ID: {} успешно удалено", id);
    }
}
