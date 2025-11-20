package com.example.project.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfig {

    @Bean
    public RabbitAdmin rabbitAdmin(ConnectionFactory connectionFactory) {
        return new RabbitAdmin(connectionFactory);
    }

    @Bean
    public Jackson2JsonMessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jsonMessageConverter());
        return template;
    }

    @Bean
    public ConnectionFactory connectionFactory(
            @Value("${spring.rabbitmq.host:rabbitmq}") String host,
            @Value("${spring.rabbitmq.port:5672}") int port,
            @Value("${spring.rabbitmq.username:guest}") String username,
            @Value("${spring.rabbitmq.password:guest}") String password) {
        CachingConnectionFactory factory = new CachingConnectionFactory(host, port);
        factory.setUsername(username);
        factory.setPassword(password);
        return factory;
    }

    // --- Exchanges ---
    @Bean
    public TopicExchange logExchange() {
        return new TopicExchange("log.exchange", true, false);
    }

    @Bean
    public TopicExchange homeExchange() {
        return new TopicExchange("home.exchange", true, false);
    }

    @Bean
    public TopicExchange authExchange() {
        return new TopicExchange("auth.exchange", true, false);
    }

    @Bean
    public TopicExchange bookingExchange() {
        return new TopicExchange("booking.exchange", true, false);
    }
    // --- Queues ---
    @Bean
    public Queue logQueue() {
        return new Queue("log.travel.agency.queue", true);
    }

    @Bean
    public Queue homeQueue() {
        return new Queue("home.travel.agency.queue", true);
    }

    @Bean
    public Queue authQueue() {
        return new Queue("auth.travel.agency.queue", true);
    }

    @Bean
    public Queue bookingQueue() {
        return new Queue("booking.travel.agency.queue", true);
    }
    // --- Bindings ---
    @Bean
    public Binding bindingLog(Queue logQueue, TopicExchange logExchange) {
        return BindingBuilder.bind(logQueue).to(logExchange).with("log.#");
    }

    @Bean
    public Binding bindingHome(Queue homeQueue, TopicExchange homeExchange) {
        return BindingBuilder.bind(homeQueue).to(homeExchange).with("home.#");
    }

    @Bean
    public Binding bindingAuth(Queue authQueue, TopicExchange authExchange) {
        return BindingBuilder.bind(authQueue).to(authExchange).with("auth.#");
    }

    @Bean
    public Binding bindingBooking(Queue bookingQueue, TopicExchange bookingExchange) {
        return BindingBuilder.bind(bookingQueue).to(bookingExchange).with("booking.#");
    }


    // --- Declarables ---
    @Bean
    public Declarables rabbitDeclarables() {
        return new Declarables(
                logExchange(),
                bookingExchange(),
                homeExchange(),
                authExchange(),
                logQueue(),
                bookingQueue(),
                homeQueue(),
                authQueue(),
                bindingLog(logQueue(), logExchange()),
                bindingHome(homeQueue(), homeExchange()),
                bindingAuth(authQueue(), authExchange()),
                bindingBooking(bookingQueue(), bookingExchange())
        );
    }


    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerFactory(
            ConnectionFactory connectionFactory,
            Jackson2JsonMessageConverter messageConverter
    ) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();

        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(messageConverter);

        factory.setConcurrentConsumers(3);
        factory.setMaxConcurrentConsumers(10);

        factory.setDefaultRequeueRejected(false);
        factory.setAcknowledgeMode(AcknowledgeMode.MANUAL);

        return factory;
    }
}