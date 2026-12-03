package az.onlinestore.user;

public interface UserService {
    UserResponse register(RegisterUserRequest request);

    UserResponse getById(Long id);
}
