package com.example.project.service;


import com.example.project.event.TourBookingCreatingEvent;
import com.example.project.event.TourBookingCreatingResponseEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;


@Slf4j
@Service
@RequiredArgsConstructor
public class BookingToTourProducer {
    private final RabbitTemplate rabbitTemplate;

    public TourBookingCreatingResponseEvent checkTourInTour(TourBookingCreatingEvent event) {
        log.info("📤 Отправка запроса в Tour сервис: {}", event);
        TourBookingCreatingResponseEvent response = (TourBookingCreatingResponseEvent) rabbitTemplate
                .convertSendAndReceive("home.exchange", "home.check.tour", event);

        log.info("📥 Получен ответ от Tour: {}", response);
        return response;
    }
}
