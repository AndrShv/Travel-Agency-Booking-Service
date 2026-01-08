package com.example.project.controller;



import com.example.project.clients.AuthClient;
import com.example.project.clients.CartClient;
import com.example.project.clients.TourClient;
import com.example.project.dto.BookingDto;
import com.example.project.exceptions.BookingNotFoundException;
import com.example.project.interfaces.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Controller
@RequestMapping("/manager/bookings")
@Secured("ROLE_MANAGER")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;
    private final TourClient tourService;
    private final AuthClient userService;
    private final CartClient cartService;


    @GetMapping
    public String getCustomBookings(Model model) {
        List<BookingDto> bookings = bookingService.getAllCustomBookings();
        model.addAttribute("bookings", bookings);
        model.addAttribute("tours", tourService.getAllTours());
        model.addAttribute("users", userService.getAllUsers());
        return "manager/bookings";
    }

    @GetMapping("/add")
    public String showAddBookingForm(Model model) {
        model.addAttribute("tours", tourService.getAllTours());
        model.addAttribute("users", userService.getAllUsers());
        return "manager/booking-form";
    }

    @PostMapping("/add")
    public String addBooking(@RequestParam UUID tourId,
                             @RequestParam UUID userId,
                             @RequestParam int quantity,
                             RedirectAttributes redirectAttributes) {
        try {
            BookingDto bookingDto = new BookingDto();
            bookingDto.setUserId(userId.toString());
            bookingDto.setTourId(tourId.toString());
            bookingDto.setPeopleCount(quantity);

            bookingService.createBooking(bookingDto);

            redirectAttributes.addFlashAttribute("success", "Бронирование успешно создано!");
            return "redirect:/manager/bookings";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка: " + e.getMessage());
            return "redirect:/manager/bookings/add";
        }
    }

    @PostMapping("/{bookingId}/addToCart")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> addBookingToCart(@PathVariable UUID bookingId) {

        Map<String, Object> response = new HashMap<>();

        try {
            BookingDto booking = bookingService.getBookingById(bookingId);

            if (booking == null) {
                throw new BookingNotFoundException("Бронирование не найдено");
            }

            UUID userId = UUID.fromString(booking.getUserId());
            UUID tourId = UUID.fromString(booking.getTourId());

            cartService.addBookingToCart(
                    userId,
                    tourId,
                    booking.getPeopleCount()
            );

            bookingService.updateBookingStatus(bookingId, "IN_CART");

            response.put("success", true);
            response.put("message", "Тур добавлен в корзину пользователя");
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

}
