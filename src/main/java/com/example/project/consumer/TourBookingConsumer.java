package com.example.project.consumer;

import com.example.project.events.TourBookingEvent;
import com.example.project.service.TourCacheService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;



@Slf4j
@Service
@RequiredArgsConstructor
public class TourBookingConsumer {

    private final TourCacheService tourCacheService;

    @RabbitListener(queues = "home.travel.agency.queue")
    public void handleTourEvent(TourBookingEvent event) {

        System.out.println("[Booking Service] Получено событие: "
                + event.getActionType()
                + " для тура " + event.getTour().getId());

        switch (event.getActionType()) {
            case "CREATED", "UPDATED" -> tourCacheService.save(event.getTour().getId(), event.getTour());
            case "DELETED" -> tourCacheService.remove(event.getTour().getId());
            default -> log.warn("Неизвестный тип события тура: {}", event.getActionType());
        }
    }
}

