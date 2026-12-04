package az.onlinestore.product;

import az.onlinestore.common.ConflictException;

public class InsufficientStockException extends ConflictException {
    public InsufficientStockException(String productName, int requested, int available) {
        super("Insufficient stock for product '" + productName + "': requested " + requested + ", available " + available);
    }
}
