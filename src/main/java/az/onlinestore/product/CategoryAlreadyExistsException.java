package az.onlinestore.product;

import az.onlinestore.common.ConflictException;

public class CategoryAlreadyExistsException extends ConflictException {
    public CategoryAlreadyExistsException(String name) {
        super("Category '" + name + "' already exists");
    }
}
