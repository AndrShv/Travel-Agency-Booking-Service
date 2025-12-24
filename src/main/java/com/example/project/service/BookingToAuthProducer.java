package com.example.project.service;

import com.example.project.event.AuthBookingResponseEvent;
import com.example.project.event.BookingAuthEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class BookingToAuthProducer {

    private final RabbitTemplate rabbitTemplate;

    public AuthBookingResponseEvent checkUserInAuth(BookingAuthEvent event) {
        log.info("📤 Отправка запроса в Tour Service: {}", event);
        AuthBookingResponseEvent response = (AuthBookingResponseEvent) rabbitTemplate
                .convertSendAndReceive("auth.exchange", "auth.check.tour", event);

        log.info("📥 Получен ответ от Tour Service: {}", response);
        return response;
    }
}
