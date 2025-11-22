package be.kdg.platformbackend.library.api;

import be.kdg.platformbackend.library.api.dto.OwnedGameDto;
import be.kdg.platformbackend.library.application.OwnedGameService;
import be.kdg.platformbackend.library.domain.OwnedGame;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.user.domain.UserId;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/owned-games")
public class OwnedGameController {
    private final OwnedGameService ownedGameService;

    public OwnedGameController(OwnedGameService ownedGameService) {
        this.ownedGameService = ownedGameService;
    }

    @PostMapping
    public ResponseEntity<Void> addOwnedGame(@RequestBody OwnedGameDto ownedGameDto) {
        ownedGameService.create(new UserId(UUID.fromString(ownedGameDto.userId())), new GameId(UUID.fromString( ownedGameDto.gameId())), ownedGameDto.hoursPlayed());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{userId}/{gameId}")
    public ResponseEntity<OwnedGameDto> getOwnedGameByUserIdAndGameId(@PathVariable UUID userId,  @PathVariable UUID gameId) {
        OwnedGame ownedGame = this.ownedGameService.getOwnedGameByUserIdAndGameId(new UserId(userId), new GameId(gameId));
        return ResponseEntity.ok(new OwnedGameDto(
                ownedGame.getUserId().id().toString(),
                ownedGame.getGameId().id().toString(),
                ownedGame.getHoursPlayed()
        ));
    }

    @PutMapping
    public ResponseEntity<Void> updateOwnedGame(@RequestBody OwnedGameDto ownedGameDto) {
        this.ownedGameService.update(UUID.fromString(ownedGameDto.userId()), UUID.fromString( ownedGameDto.gameId()), ownedGameDto.hoursPlayed());
        return ResponseEntity.ok().build();
    }
}
