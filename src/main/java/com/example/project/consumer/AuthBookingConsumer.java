package com.example.project.consumer;

import com.example.project.events.AuthBookingEvent;
import com.example.project.service.UserCacheService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import com.example.project.events.AuthBookingEvent;
import com.example.project.service.UserCacheService;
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
public class AuthBookingConsumer {

    private final UserCacheService userCacheService;

    @RabbitListener(queues = "booking.travel.agency.queue")
    public void handle(AuthBookingEvent event, Message msg, Channel channel) throws IOException {

        try {
            log.info("[Booking Service] User event received: {}", event);
            userCacheService.save(event);

            channel.basicAck(msg.getMessageProperties().getDeliveryTag(), false);
        } catch (Exception e) {
            log.error("Error while processing Auth event", e);

            channel.basicNack(msg.getMessageProperties().getDeliveryTag(), false, false);
        }
    }
}
