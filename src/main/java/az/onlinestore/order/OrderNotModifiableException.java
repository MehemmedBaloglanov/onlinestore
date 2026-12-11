package az.onlinestore.order;

import az.onlinestore.common.ConflictException;

public class OrderNotModifiableException extends ConflictException {
    public OrderNotModifiableException(OrderStatus currentStatus) {
        super("Items can only be added to orders in CREATED status, current status: " + currentStatus);
    }
}
