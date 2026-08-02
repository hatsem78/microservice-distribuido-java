package notification_service.config;

import notification_service.event.OrderCancelEvent;
import notification_service.event.OrderConfirmationEvent;
import notification_service.event.OrderPlacedEvent;
import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.DefaultClassMapper;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class RabbitMQConfig {
    public static final String EXCHANGE_NAME = "order-events";

    @Bean
    public MessageConverter messageConverter(){
        // Usamos la version moderna de Jackson para spring boot 4
        JacksonJsonMessageConverter converter = new JacksonJsonMessageConverter();
        DefaultClassMapper classMapper = new DefaultClassMapper();

        //Permitimos que confíe en nuestros pquetes de eventos
        classMapper.setTrustedPackages("*");

        //Mapeamos las entidades
        //Nombre de clase que viene en el emisor -> clase local que recibe
        Map<String, Class<?>> idClassMapping = new HashMap<>();

        //si viene un OrderPlacedEvent desde inventario lo tratamos como OrderConfirmedEvent local
        idClassMapping.put("inventory_service.event.OrderConfirmationEvent.java", OrderConfirmationEvent.class);

        //si viene un OrderPlacedEvent desde inventario lo tratamos como OrderConfirmedEvent local
        idClassMapping.put("inventory_service.event.OrderCancelEvent.java", OrderCancelEvent.class);

        classMapper.setIdClassMapping(idClassMapping);
        converter.setClassMapper(classMapper);

        return converter;
    }

    @Bean
    public Queue notificationQueue() {
        return QueueBuilder.durable("notification-queue")
                .withArgument("x-dead-letter-exchange", "notification-dlx")
                .withArgument("x-dead-letter-routing-key", "notification.deed")
                .build();
    }


    @Bean
    public TopicExchange orderEventsExchange() {
        return new TopicExchange(EXCHANGE_NAME);
    }

    @Bean
    public Binding bindingConfirmed(Queue notificationQueue, TopicExchange orderEventsExchange) {
        return BindingBuilder.bind(notificationQueue).
                to(orderEventsExchange)
                .with("order.confirmed");
    }

    @Bean
    public Binding bindingCancelled(Queue notificationQueue, TopicExchange orderEventsExchange) {
        return BindingBuilder.bind(notificationQueue).
                to(orderEventsExchange)
                .with("order.cancelled");
    }


    @Bean
    public DirectExchange deedLetterExchange() {
        return new DirectExchange("notification-dlx");
    }

    @Bean
    public Queue deedLetterQueue() {
        return new Queue("notification-queue", true);
    }

    @Bean
    public Binding bindingDeedLetter(Queue deedLetterQueue, DirectExchange deedLetterExchange) {
        return BindingBuilder.bind(deedLetterQueue).
                to(deedLetterExchange)
                .with("notification.deed");
    }
}