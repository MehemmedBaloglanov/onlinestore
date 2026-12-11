package az.onlinestore.order;

public enum OrderStatus {

    CREATED,
    PAID,
    SHIPPED,
    DELIVERED,
    CANCELLED;


    public boolean canTransitionTo(OrderStatus target) {
        return switch (this) {
            case CREATED -> (target == PAID) || (target == CANCELLED);
            case PAID -> (target == SHIPPED) || (target == CANCELLED);
            case SHIPPED -> (target == DELIVERED);
            case DELIVERED, CANCELLED -> false;
        };
    }


}
