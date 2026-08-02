package inventory_service.event;

public record OrderCancelEvent(
        String orderNumber,
        String email,
        String reason
) {
}
