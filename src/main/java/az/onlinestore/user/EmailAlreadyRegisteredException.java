package az.onlinestore.user;

import az.onlinestore.common.ConflictException;

public class EmailAlreadyRegisteredException extends ConflictException {
    public EmailAlreadyRegisteredException(String email) {
        super(email + " already registered!");
    }
}
