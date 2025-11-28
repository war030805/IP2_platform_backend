package be.kdg.platformbackend.library.api;

import be.kdg.platformbackend.library.api.dto.OwnedGameDto;
import be.kdg.platformbackend.library.api.dto.OwnedGameViewModel;
import be.kdg.platformbackend.library.application.OwnedGameService;
import be.kdg.platformbackend.library.domain.OwnedGame;
import be.kdg.platformbackend.lobby.application.LobbyService;
import be.kdg.platformbackend.shop.api.dto.GameDto;
import be.kdg.platformbackend.shop.application.GamesService;
import be.kdg.platformbackend.shop.domain.game.Game;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.user.domain.UserId;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/owned-games")
public class OwnedGameController {
    private final OwnedGameService ownedGameService;
    private final GamesService gamesService;
    private final RestClient restClient;

    public OwnedGameController(OwnedGameService ownedGameService, GamesService gamesService, RestClient.Builder builder) {
        this.ownedGameService = ownedGameService;
        this.gamesService = gamesService;
        this.restClient = builder.build();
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

    @GetMapping
    public ResponseEntity<List<OwnedGameViewModel>> getOwnedGameByUserId(@AuthenticationPrincipal Jwt token) {
        List<OwnedGame> ownedGames = ownedGameService.getOwnedGamesByUserId(new UserId(UUID.fromString(token.getSubject())));
        List<Game> games = ownedGames.stream().map(g -> {
            return gamesService.findGameById(g.getGameId());
        }).toList();

        List<OwnedGameViewModel> ownedGameViewModes =  ownedGames.stream().map(ownedGame -> new OwnedGameViewModel(
                GameDto.from(gamesService.findGameById(ownedGame.getGameId())),
                ownedGame.getUserId().id().toString(),
                ownedGame.getHoursPlayed()
        )).toList();


        return ResponseEntity.ok(ownedGameViewModes);
    }

    @PutMapping
    public ResponseEntity<Void> updateOwnedGame(@RequestBody OwnedGameDto ownedGameDto) {
        this.ownedGameService.update(UUID.fromString(ownedGameDto.userId()), UUID.fromString( ownedGameDto.gameId()), ownedGameDto.hoursPlayed());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{gameId}/start")
    public ResponseEntity<String> startGame(
            @PathVariable UUID gameId
    ) {
        var game=gamesService.findGameById(new GameId(gameId));

        restClient.post()
                .uri(game.getUrlToGame()+"/api/games/create")
                .body()
    }
}
