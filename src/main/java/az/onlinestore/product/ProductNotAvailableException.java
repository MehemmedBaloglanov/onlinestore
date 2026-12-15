package az.onlinestore.product;

import az.onlinestore.common.ConflictException;

public class ProductNotAvailableException extends ConflictException {
    public ProductNotAvailableException(String productName) {
        super("Product '" + productName + "' is no longer available");
    }
}
