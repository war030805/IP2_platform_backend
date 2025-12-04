package be.kdg.platformbackend.user.api.dto;

import be.kdg.platformbackend.user.domain.User;
import be.kdg.platformbackend.user.domain.UserId;

public record UserDto (UserId id, String username, String displayName, String email, String bio) {
    public User toDomain(){
        return new User(id, username, displayName, email, bio);
    }
}
