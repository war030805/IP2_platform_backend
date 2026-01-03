package be.kdg.platformbackend.library.api;

import be.kdg.platformbackend.library.api.dto.OwnedGameViewModel;
import be.kdg.platformbackend.library.application.OwnedGameService;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.user.domain.UserId;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/owned-games")
public class OwnedGameController {
    private final OwnedGameService ownedGameService;

    public OwnedGameController(OwnedGameService ownedGameService) {
        this.ownedGameService = ownedGameService;
    }

    @GetMapping("/{gameId}")
    public ResponseEntity<OwnedGameViewModel> getOwnedGameByUserIdAndGameId(
            @AuthenticationPrincipal Jwt token,
            @PathVariable UUID gameId
    ) {
        var ownedGame = this.ownedGameService.getOwnedGameByUserIdAndGameId(UserId.fromToken(token), new GameId(gameId));
        return ResponseEntity.ok(ownedGame);
    }

    @GetMapping
    public ResponseEntity<List<OwnedGameViewModel>> getOwnedGameByUserId(@AuthenticationPrincipal Jwt token) {
        var ownedGames = ownedGameService.getOwnedGamesByUserId(new UserId(UUID.fromString(token.getSubject())));
        return ResponseEntity.ok(ownedGames);
    }
}
