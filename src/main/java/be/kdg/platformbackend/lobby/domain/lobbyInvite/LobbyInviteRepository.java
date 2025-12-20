package be.kdg.platformbackend.lobby.domain.lobbyInvite;

import be.kdg.platformbackend.lobby.domain.LobbyId;
import be.kdg.platformbackend.user.domain.UserId;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface LobbyInviteRepository {
    void save(LobbyInvite lobbyInvite);

    List<LobbyInvite> findLobbyInvitesByUserIdSeenInlastTime(UserId userId, boolean b, LocalDateTime localDateTime);

    void saveAll(List<LobbyInvite> lobbyInvites);

    Optional<LobbyInvite> findById(LobbyInviteId lobbyInviteId);

    List<LobbyInvite> findLobbyInvitesByUserIdAndLobbyId(UserId userId, LobbyId lobbyId);
}
