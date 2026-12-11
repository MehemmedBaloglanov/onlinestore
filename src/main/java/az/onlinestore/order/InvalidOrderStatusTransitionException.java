package az.onlinestore.order;

import az.onlinestore.common.ConflictException;

public class InvalidOrderStatusTransitionException extends ConflictException {
    public InvalidOrderStatusTransitionException(OrderStatus from, OrderStatus to) {
        super("Cannot change order status from " + from + " to " + to);
    }
}
