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
        log.info("📤 Отправка запроса в Auth сервис: {}", event);
        AuthBookingResponseEvent response = (AuthBookingResponseEvent) rabbitTemplate
                .convertSendAndReceive("auth.travel.agency.exchange", "auth.user.check", event);

        log.info("📥 Получен ответ от Auth: {}", response);
        return response;
    }
}
