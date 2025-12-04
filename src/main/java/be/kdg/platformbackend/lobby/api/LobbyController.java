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

import java.util.UUID;

@RestController
@RequestMapping("/api/lobby")
public class LobbyController {
    private final LobbyService lobbyService;

    public LobbyController(LobbyService lobbyService) {
        this.lobbyService = lobbyService;
    }

    @PostMapping
    public ResponseEntity<Void> addLobby(@RequestBody LobbyDto lobbyDto) {
        lobbyService.create(new GameId(UUID.fromString(lobbyDto.gameId())), new UserId(UUID.fromString(lobbyDto.host())));
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{host}/{gameId}")
    public ResponseEntity<LobbyViewModel> getLobbyByGameIdAndHost(@PathVariable String host, @PathVariable String gameId) {
        Lobby lobby = lobbyService.findByGameIdAndHost(new GameId(UUID.fromString(gameId)), new UserId(UUID.fromString(host)));

        if(lobby == null){
            return ResponseEntity.notFound().build();
        }

        LobbyViewModel lobbyViewModel = new LobbyViewModel(
                lobby.getGameId().id().toString(),
                lobby.getHost().id().toString(),
                lobby.getPlayerTwo() != null ? lobby.getPlayerTwo().id().toString() : null,
                lobby.getStatus().toString()

        );

        return ResponseEntity.ok(lobbyViewModel);
    }

    @GetMapping("/{lobbyId}/join")
    public ResponseEntity<Void> joinLobby(
            @PathVariable UUID lobbyId,
            @AuthenticationPrincipal Jwt token
    ) {
        var userId= UserId.fromToken(token);
        var lobbyIdObject= new LobbyId(lobbyId);

        lobbyService.joinLobby(userId, lobbyIdObject);
    }
}
