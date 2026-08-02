package notification_service.listener;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import notification_service.event.OrderCancelEvent;
import notification_service.event.OrderConfirmationEvent;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
@RabbitListener(queues = "notification-queue")
public class OrderEventListener {

    private final JavaMailSender mailSender;

    @RabbitHandler
    public void handlerOrderConfirmedEvent(OrderConfirmationEvent event) {

        log.info("Pedido confirmado para la orden: {}", event.orderNumber());


        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("pedidos@ecommers.com");
        message.setTo(event.email());
        message.setSubject("Order confirmada - " + event.orderNumber());

        message.setText(
                "Hola! \n\n" +
                        "Tu pedido con número" + event.orderNumber() + "ha sido recibido exitosamente \n" +
                        "Pronto recibirás más noticias sobre el envió. \n\n" +
                        "Gracias por comprar con nosotros"
        );

        mailSender.send(message);

        log.info("Enviando correo de confirmación a: {}", event.email());
        log.info("Correo enviado exitosamente para la orden: {}", event.orderNumber());


    }

    @RabbitHandler
    public void handlerOrderCancelledEvent(OrderCancelEvent event) {

        log.info("Pedido cancelado para la orden: {}", event.orderNumber());

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("pedidos@ecommers.com");
        message.setTo(event.email());
        message.setSubject("Order cancelada - " + event.orderNumber());

        message.setText(
                "Hola! \n\n" +
                        "Tu pedido con número" + event.orderNumber() + "ha sido cancelado \n" +
                        "Motivo:" + event.reason() + " \n\n" +
                        "Si se realizo algún cargo, será reembolsado a la brevedad"
        );

        mailSender.send(message);

        log.info("Enviando correo de cancelación a: {}", event.email());
        log.info("Correo enviado cancelación para la orden: {}", event.orderNumber());

    }

}
