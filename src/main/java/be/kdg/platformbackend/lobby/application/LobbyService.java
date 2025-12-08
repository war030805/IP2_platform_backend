package be.kdg.platformbackend.lobby.application;

import be.kdg.platformbackend.library.api.dto.GameStart;
import be.kdg.platformbackend.lobby.domain.*;
import be.kdg.platformbackend.shop.application.GamesService;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.user.application.UserService;
import be.kdg.platformbackend.user.domain.UserId;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class LobbyService {
    private final LobbyRepository lobbies;
    private final UserService userService;
    private final GamesService gamesService;
    private final RestClient restClient;

    public LobbyService(LobbyRepository lobbies, UserService userService, GamesService gamesService, RestClient.Builder builder) {
        this.lobbies = lobbies;
        this.userService = userService;
        this.gamesService = gamesService;
        this.restClient = builder.build();
    }

    public void create(GameId gameId, UserId host) {
        userService.findById(host); //gewoon om te kijken dat die al bestaat of niet
        if(this.findByGameIdAndHost(gameId, host) != null) throw new LobbyException("Player cannot create another lobby while hosting one");

        var game= gamesService.findGameById(gameId);
        Lobby lobby = new Lobby(
                new LobbyId(UUID.randomUUID()),
                gameId,
                host,
                game.getMaxPlayers(),
                game.getMinPlayers()
        );

        this.lobbies.save(lobby);
    }

    public Lobby findByGameIdAndHost(GameId gameId, UserId host) {
        return this.lobbies.findByGameIdPlayerOne(gameId.id(),host.id()).orElse(null);
    }

    public Lobby joinLobby(UserId userId, LobbyId lobbyId) {
        var lobby=lobbies.findById(lobbyId)
                .orElseThrow(lobbyId::notFound);

        lobby.join(userId);

        lobbies.save(lobby);

        return lobby;
    }

    public GameStart startGame(LobbyId lobbyId, UserId host, Jwt token) {
        var lobby=lobbies.findById(lobbyId)
                .orElseThrow(lobbyId::notFound);

        if (!lobby.getHost().equals(host)) {
            throw new LobbyException("only host can start game");
        }

        lobby.canStartGame();
        var game= gamesService.findGameById(lobby.getGameId());
        var gameStart= restClient.post()
                .uri(game.getUrlToGame())
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .headers(headers -> headers.setBearerAuth(token.getTokenValue()))
                .body(new GameStart(
                        game.getId().id(),
                        lobby.getHost().id(),
                        lobby.getMembers().stream()
                                .map(UserId::id)
                                .toList(),
                        null))
                .retrieve()
                .body(GameStart.class);

        if (gameStart==null) {
            throw new LobbyException("could not start game");
        }
        lobby.canStartGame(gameStart);
        lobbies.save(lobby);
        return gameStart;
    }


    public List<Lobby> getAllLobbiesFromGameId(GameId gameId, UserId playerId) {
        userService.findById(playerId);
        return lobbies.findByGameId(gameId);
    }

    public Lobby getLobby(LobbyId lobbyId) {
        return lobbies.findById(lobbyId)
                .orElseThrow(lobbyId::notFound);
    }
}
