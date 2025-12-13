package be.kdg.platformbackend.lobby.api.dto;

import java.util.UUID;

public record LobbyInviteDto(
        String inviterName,
        UUID lobbyId,
        String gameName,
        UUID id
) {
}
