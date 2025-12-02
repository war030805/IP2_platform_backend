package be.kdg.platformbackend.library.api;

import be.kdg.platformbackend.library.api.dto.GameStart;
import be.kdg.platformbackend.library.api.dto.OwnedGameDto;
import be.kdg.platformbackend.library.api.dto.OwnedGameViewModel;
import be.kdg.platformbackend.library.application.OwnedGameService;
import be.kdg.platformbackend.library.domain.OwnedGame;
import be.kdg.platformbackend.lobby.application.LobbyService;
import be.kdg.platformbackend.lobby.domain.Lobby;
import be.kdg.platformbackend.shop.api.dto.GameDto;
import be.kdg.platformbackend.shop.application.GamesService;
import be.kdg.platformbackend.shop.domain.game.Game;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.user.application.UserService;
import be.kdg.platformbackend.user.domain.UserId;
import org.springframework.http.MediaType;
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
    private final LobbyService lobbyService;
    private final UserService userService;

    public OwnedGameController(OwnedGameService ownedGameService, GamesService gamesService,
                               RestClient.Builder builder, LobbyService lobbyService, UserService userService) {
        this.ownedGameService = ownedGameService;
        this.gamesService = gamesService;
        this.restClient = builder.build();
        this.lobbyService = lobbyService;
        this.userService = userService;
    }

    @GetMapping("/{userId}/{gameId}")
    public ResponseEntity<OwnedGameDto> getOwnedGameByUserIdAndGameId(@PathVariable UUID userId,  @PathVariable UUID gameId) {
        OwnedGame ownedGame = this.ownedGameService.getOwnedGameByUserIdAndGameId(new UserId(userId), new GameId(gameId));
        return ResponseEntity.ok(new OwnedGameDto(
                userId.toString(),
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
                token.getSubject(),
                ownedGame.getHoursPlayed()
        )).toList();


        return ResponseEntity.ok(ownedGameViewModes);
    }

    @PutMapping
    public ResponseEntity<Void> updateOwnedGame(@RequestBody OwnedGameDto ownedGameDto) {
        userService.updateOwnedGame(
                UserId.createFromString(ownedGameDto.userId()),
                GameId.createFromString(ownedGameDto.gameId()),
                ownedGameDto.hoursPlayed()
        );
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{gameId}/start")
    public ResponseEntity<String> startGame(
            @PathVariable UUID gameId,
            @AuthenticationPrincipal Jwt token
    ) {
        var gameIdObject=new GameId(gameId);
        var playerId=UserId.createFromToken(token);

        var game=gamesService.findGameById(gameIdObject);

        Lobby lobby= lobbyService.findByGameIdAndHost(gameIdObject,playerId);
        GameStart gameStart=restClient.post()
                .uri(game.getUrlToGame())
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .headers(headers -> headers.setBearerAuth(token.getTokenValue()))
                .body(new GameStart(null, lobby.getHost().id(), lobby.getPlayerTwo().id(),null))                             // body meesturen
                .retrieve()
                .body(GameStart.class);

        if (gameStart==null) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(gameStart.urlFrontEnd());
    }
}
