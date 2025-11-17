package com.example.project.consumer;

import com.example.project.events.AuthBookingEvent;
import com.example.project.service.UserCacheService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthBookingConsumer {
    private final UserCacheService userCacheService;


    @RabbitListener(queues = "booking.travel.agency.queue")
    public void handleTourCreated(AuthBookingEvent event) {
        System.out.println("[Booking Service] Получено событие аутентификации пользователя: "
                + event.getUserId() + " (" + event.getUsername() + "), Действие: " + event.getEmail());
        userCacheService.save(event);

    }

}
