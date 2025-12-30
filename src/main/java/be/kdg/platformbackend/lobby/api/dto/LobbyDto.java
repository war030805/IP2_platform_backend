package be.kdg.platformbackend.lobby.api.dto;

import be.kdg.platformbackend.lobby.domain.Lobby;
import be.kdg.platformbackend.user.domain.UserId;

import java.util.List;
import java.util.UUID;

public record LobbyDto(UUID id, UUID gameId, UUID hostId, String lobbyStatus,int maxPlayers,
                       int minPlayers, List<UUID> members, String toGameUrl, boolean privateLobby, int botCount) {
    public static LobbyDto fromDomain(Lobby lobby) {
        UUID hostId=null;
        if (lobby.getHost()!=null) {
            hostId= lobby.getHost().id();
        }
        return new LobbyDto(
                lobby.getId().id(),
                lobby.getGameId().id(),
                hostId,
                lobby.getStatus().toString(),
                lobby.getMaxPlayers(),
                lobby.getMinPlayers(),
                lobby.getMembers().stream()
                        .map(UserId::id)
                        .toList(),
                lobby.getToGameUrl(),
                lobby.isPrivateLobby(),
                lobby.getBotCount()
        );
    }
}
