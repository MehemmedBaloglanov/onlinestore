package az.onlinestore.user;

import lombok.Builder;

@Builder
public record UserResponse(
        Long id,

        String firstName,

        String lastName,

        String email) {

}
