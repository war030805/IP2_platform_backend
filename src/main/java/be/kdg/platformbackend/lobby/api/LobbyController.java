package be.kdg.platformbackend.lobby.api;

import be.kdg.platformbackend.lobby.api.dto.LobbyDto;
import be.kdg.platformbackend.lobby.api.dto.LobbyViewModel;
import be.kdg.platformbackend.lobby.application.LobbyService;
import be.kdg.platformbackend.lobby.domain.Lobby;
import be.kdg.platformbackend.lobby.domain.LobbyId;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.user.domain.UserId;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/lobby")
public class LobbyController {
    private final LobbyService lobbyService;

    public LobbyController(LobbyService lobbyService) {
        this.lobbyService = lobbyService;
    }

    @PostMapping("/{gameId}/game")
    public ResponseEntity<LobbyDto> addLobby(
            @PathVariable UUID gameId,
            @AuthenticationPrincipal Jwt token
    ) {
        var lobby=lobbyService.create(new GameId(gameId), UserId.createFromToken(token));
        return ResponseEntity.ok(
                LobbyDto.fromDomain(lobby)
        );
    }

    @GetMapping("/{host}/{gameId}")
    public ResponseEntity<LobbyViewModel> getLobbyByGameIdAndHost(@PathVariable String host, @PathVariable String gameId) {
        Lobby lobby = lobbyService.findByGameIdAndHost(new GameId(UUID.fromString(gameId)), new UserId(UUID.fromString(host)));

        LobbyViewModel lobbyViewModel = new LobbyViewModel(
                lobby.getGameId().id().toString(),
                lobby.getHost().id().toString(),
                lobby.getMembers().stream().map(UserId::id).toList(),
                lobby.getStatus().toString()
        );

        return ResponseEntity.ok(lobbyViewModel);
    }

    @PostMapping("/{lobbyId}/join")
    public ResponseEntity<LobbyDto> joinLobby(
            @PathVariable UUID lobbyId,
            @AuthenticationPrincipal Jwt token
    ) {
        var userId = UserId.fromToken(token);
        var lobbyIdObject = new LobbyId(lobbyId);

        var lobby = lobbyService.joinLobby(userId, lobbyIdObject);

        return ResponseEntity.ok(LobbyDto.fromDomain(lobby));
    }

    @PostMapping("/{lobbyId}/start")
    public ResponseEntity<String> startGame(
            @PathVariable UUID lobbyId,
            @AuthenticationPrincipal Jwt token
    ) {
        var gameIdObject = new LobbyId(lobbyId);
        var playerId = UserId.createFromToken(token);

        String gameUrl = lobbyService.startGame(gameIdObject, playerId, token);
        return ResponseEntity.ok(gameUrl);
    }


    @GetMapping("/{gameId}/game")
    public ResponseEntity<List<LobbyDto>> getAllPublicLobbiesFromGame(
            @AuthenticationPrincipal Jwt token,
            @PathVariable UUID gameId
    ) {
        var gameIdObject = new GameId(gameId);
        var playerId = UserId.createFromToken(token);
        List<Lobby> lobbies = lobbyService.getAllPublicLobbiesFromGameId(gameIdObject, playerId);

        return ResponseEntity.ok(lobbies.stream()
                .map(LobbyDto::fromDomain)
                .toList());
    }


    @GetMapping("/{lobbyId}")
    public ResponseEntity<LobbyDto> getLobbyById(
            @AuthenticationPrincipal Jwt ignoredToken,
            @PathVariable UUID lobbyId
    ){
        return ResponseEntity.ok(LobbyDto.fromDomain(lobbyService.getLobby(new LobbyId(lobbyId))));
    }


    @PostMapping("/{lobbyId}/private")
    public ResponseEntity<LobbyDto> setPrivate(
            @PathVariable UUID lobbyId,
            @AuthenticationPrincipal Jwt token
    ) {
        var lobby = lobbyService.setLobbyPrivate(new LobbyId(lobbyId), UserId.createFromToken(token));
        return ResponseEntity.ok(LobbyDto.fromDomain(lobby));
    }

    @PostMapping("/{lobbyId}/public")
    public ResponseEntity<LobbyDto> setPublic(
            @PathVariable UUID lobbyId,
            @AuthenticationPrincipal Jwt token
    ) {
        var lobby = lobbyService.setLobbyPublic(new LobbyId(lobbyId), UserId.createFromToken(token));
        return ResponseEntity.ok(LobbyDto.fromDomain(lobby));
    }


    @PostMapping("/{lobbyId}/leave")
    public ResponseEntity<LobbyDto> leaveLobby(
            @AuthenticationPrincipal Jwt token,
            @PathVariable UUID lobbyId
    ) {
        Lobby lobby=lobbyService.leaveLobby(UserId.fromToken(token), new LobbyId(lobbyId));

        return ResponseEntity.ok(LobbyDto.fromDomain(lobby));
    }

    @PatchMapping("/{lobbyId}/addBot")
    public ResponseEntity<Void> addBotToLobby(
            @PathVariable UUID lobbyId,
            @AuthenticationPrincipal Jwt token
    ) {
        lobbyService.addBotToLobby(new LobbyId(lobbyId), UserId.createFromToken(token));
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/{lobbyId}/removeBot")
    public ResponseEntity<Void> removeBotFromLobby(
            @PathVariable UUID lobbyId,
            @AuthenticationPrincipal Jwt token
    ) {
        lobbyService.removeBotFromLobby(new LobbyId(lobbyId), UserId.createFromToken(token));
        return ResponseEntity.ok().build();
    }

    @GetMapping("/partOfLobby")
    public ResponseEntity<List<LobbyDto>> getLobbiesPlayerIsPartOf(
            @AuthenticationPrincipal Jwt token
    ) {
        List<Lobby> lobbies= lobbyService.findAllLobbiesWhereIsPartOf(UserId.fromToken(token));

        return ResponseEntity.ok(
                lobbies.stream()
                        .map(LobbyDto::fromDomain)
                        .toList()
        );
    }

    @GetMapping("/{lobbyId}/isPartOfLobby")
    public ResponseEntity<Boolean> isPartOfLobby(
            @PathVariable UUID lobbyId,
            @AuthenticationPrincipal Jwt token
    ) {
        return ResponseEntity.ok(lobbyService.isPartOfLobby(new LobbyId(lobbyId), UserId.fromToken(token)));
    }
}
