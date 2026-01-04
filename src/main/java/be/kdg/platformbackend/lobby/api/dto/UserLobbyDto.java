package be.kdg.platformbackend.lobby.api.dto;

import be.kdg.platformbackend.user.domain.User;
import be.kdg.platformbackend.user.domain.UserId;

import java.util.UUID;

public record UserLobbyDto(UUID id, String displayName) {

    public static UserLobbyDto fromUser(User user) {
        return new UserLobbyDto(
                user.getId().id(),
                user.getDisplayName()
        );
    }
}
