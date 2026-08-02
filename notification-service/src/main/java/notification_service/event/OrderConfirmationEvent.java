package notification_service.event;


import lombok.Builder;

@Builder
public record OrderConfirmationEvent(
        String orderNumber,
        String email
) {
}
