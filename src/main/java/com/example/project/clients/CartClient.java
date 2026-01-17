package com.example.project.clients;


import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@FeignClient(name = "cart-service", url = "${CART_SERVICE_URL}")
public interface CartClient {

    @PostMapping("/api/cart/add-booking")
    void addBookingToCart(@RequestParam UUID userId,
                          @RequestParam UUID tourId,
                          @RequestParam int quantity);
}

