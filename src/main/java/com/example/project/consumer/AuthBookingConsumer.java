package com.example.project.consumer;

import com.example.project.event.AuthBookingEvent;
import com.example.project.service.UserCacheService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;

import java.io.IOException;


@Slf4j
@Service
@RequiredArgsConstructor
public class AuthBookingConsumer {

    private final UserCacheService userCacheService;

    @RabbitListener(queues = "booking.travel.agency.queue", containerFactory = "rabbitListenerFactory")
    public void handle(AuthBookingEvent event, Message msg, Channel channel) throws IOException {
        log.info("📨 Consumer сработал! Получено событие...");
        log.info("Event type: {}", event.getClass().getName());
        log.info("Event content: {}", event);

        try {
            log.info("[Booking Service] ✨ User event received: {}", event);
            log.info("[Booking Service] Сохраняю пользователя в кэш: {}", event.getUsername());

            userCacheService.save(event);

            log.info("[Booking Service] ✅ Пользователь успешно сохранен в кэш!");
            channel.basicAck(msg.getMessageProperties().getDeliveryTag(), false);
            log.info("[Booking Service] Acknowledgment отправлен");

        } catch (Exception e) {
            log.error("[Booking Service] ❌ Error while processing Auth event", e);
            channel.basicNack(msg.getMessageProperties().getDeliveryTag(), false, false);
        }
    }

    @PostConstruct
    public void init() {
        System.out.println("🔥 Booking listener LOADED!!!");
    }

}
