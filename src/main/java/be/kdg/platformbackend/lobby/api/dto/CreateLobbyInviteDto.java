package be.kdg.platformbackend.lobby.api.dto;

import java.util.UUID;

public record CreateLobbyInviteDto(
        UUID lobbyId,
        UUID invitedId
) {
}
