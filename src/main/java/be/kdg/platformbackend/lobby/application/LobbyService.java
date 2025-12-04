package be.kdg.platformbackend.lobby.application;

import be.kdg.platformbackend.lobby.domain.*;
import be.kdg.platformbackend.shared.domain.NotFoundException;
import be.kdg.platformbackend.shop.application.GamesService;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.user.application.UserService;
import be.kdg.platformbackend.user.domain.UserId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class LobbyService {
    private final LobbyRepository lobbies;
    private final UserService userService;

    public LobbyService(LobbyRepository lobbies, UserService userService) {
        this.lobbies = lobbies;
        this.userService = userService;
    }

    public void create(GameId gameId, UserId host) {
        userService.findById(host); //gewoon om te kijken dat die al bestaat of niet
        if(this.findByGameIdAndHost(gameId, host) != null) throw new LobbyException("Player cannot create another lobby while hosting one");

        Lobby lobby = new Lobby(
                new LobbyId(UUID.randomUUID()),
                gameId,
                host,
                null,
                LobbyStatus.AWAITING_PLAYERS,

        );

        this.lobbies.create(lobby);
    }

    public Lobby findByGameIdAndHost(GameId gameId, UserId host) {
        return this.lobbies.findByGameIdPlayerOne(gameId.id(),host.id()).orElse(null);
    }

    public void update(Lobby lobby) {
        this.lobbies.update(lobby);
    }

    public void joinLobby(UserId userId, LobbyId lobbyId) {
        var lobby=lobbies.findById(lobbyId)
                .orElseThrow(() -> NotFoundException.notFoundForCompoundKey(userId, lobbyId));

        lobby.join(userId);

        lobbies.save(lobby);
    }
}
