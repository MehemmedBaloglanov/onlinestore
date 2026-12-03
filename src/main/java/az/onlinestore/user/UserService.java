package az.onlinestore.user;

public interface UserService {
    UserResponse register(String firstName, String lastName, String email);

    UserResponse getById(Long id);
}
