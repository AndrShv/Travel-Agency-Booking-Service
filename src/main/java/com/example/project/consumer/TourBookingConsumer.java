package com.example.project.consumer;

import com.example.project.event.TourBookingEvent;
import com.example.project.service.TourCacheService;
import com.rabbitmq.client.Channel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Slf4j
@Service
@RequiredArgsConstructor
public class TourBookingConsumer {

    private final TourCacheService tourCacheService;

    @RabbitListener(queues = "home.travel.agency.queue", containerFactory = "rabbitListenerFactory")
    public void handle(TourBookingEvent event, Message msg, Channel channel) throws IOException {

        try {
            log.info("[Booking Service] Received tour event: {}", event.getActionType());

            switch (event.getActionType()) {
                case "CREATED", "UPDATED" ->
                        tourCacheService.save(event.getTour().getId(), event.getTour());

                case "DELETED" ->
                        tourCacheService.remove(event.getTour().getId());

                default ->
                        log.warn("Unknown event type: {}", event.getActionType());
            }

            channel.basicAck(msg.getMessageProperties().getDeliveryTag(), false);

        } catch (Exception e) {
            log.error("Error while processing Tour event", e);
            channel.basicNack(msg.getMessageProperties().getDeliveryTag(), false, false);
        }
    }
}
