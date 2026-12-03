package az.onlinestore.user;

public record RegisterUserRequest(
        String firstName,
        String lastName,
        String email
) {
}
