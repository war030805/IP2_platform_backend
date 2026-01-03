package be.kdg.platformbackend.lobby.api;

import be.kdg.platformbackend.lobby.api.dto.CreateLobbyInviteDto;
import be.kdg.platformbackend.lobby.api.dto.LobbyInviteDto;
import be.kdg.platformbackend.lobby.application.LobbyInviteService;
import be.kdg.platformbackend.lobby.domain.LobbyId;
import be.kdg.platformbackend.lobby.domain.lobbyInvite.LobbyInviteId;
import be.kdg.platformbackend.user.domain.UserId;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/lobby-invite")
public class LobbyInviteController {
    private final LobbyInviteService lobbyInviteService;

    public LobbyInviteController(LobbyInviteService lobbyInviteService) {
        this.lobbyInviteService = lobbyInviteService;
    }


    @PostMapping
    public ResponseEntity<LobbyInviteDto> addLobbyInvite(
            @AuthenticationPrincipal Jwt token,
            @RequestBody CreateLobbyInviteDto createLobbyInviteDto
    ) {
        var dto=lobbyInviteService.addLobbyInvite(
                UserId.createFromToken(token),
                new UserId(createLobbyInviteDto.invitedId()),
                new LobbyId(createLobbyInviteDto.lobbyId())
        );
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/last10")
    public ResponseEntity<List<LobbyInviteDto>> getLobbyInvitesOfLast10Seconds(
            @AuthenticationPrincipal Jwt token
    ) {
        var userId= UserId.createFromToken(token);

        return ResponseEntity.ok(
                lobbyInviteService.getLobbyInvitesOfLast10Seconds(userId)
        );
    }

    @PutMapping("/{lobbyInviteId}")
    public ResponseEntity<Void> setSeen(
            @PathVariable("lobbyInviteId") UUID id
    ) {
        lobbyInviteService.setSeen(new LobbyInviteId(id));

        return ResponseEntity.ok().build();
    }

    @GetMapping("/{lobbyId}/lobbyInvites")
    public ResponseEntity<List<LobbyInviteDto>> getLobbyInvitesOfLobby(
            @AuthenticationPrincipal Jwt token,
            @PathVariable UUID lobbyId
    ) {
        var userId= UserId.createFromToken(token);

        return ResponseEntity.ok(
                lobbyInviteService.getLobbyInvitesOfLobbyForUser(new LobbyId(lobbyId), userId)
        );
    }
}
