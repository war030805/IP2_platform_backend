package be.kdg.platformbackend.shop.api;

import be.kdg.platformbackend.shop.api.dto.GameDto;
import be.kdg.platformbackend.shop.api.dto.GameUrlDto;
import be.kdg.platformbackend.shop.api.dto.UserAchievementDto;
import be.kdg.platformbackend.shop.application.AchievementService;
import be.kdg.platformbackend.shop.application.GamesService;
import be.kdg.platformbackend.shop.domain.game.Game;
import be.kdg.platformbackend.shop.domain.game.UserFavorite;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.shop.domain.identifiers.UserFavoriteId;

import be.kdg.platformbackend.user.domain.UserId;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/games")
public class GamesController {
    private final GamesService gamesService;
    private final AchievementService achievementService;

    public GamesController(GamesService gamesService, AchievementService achievementService) {
        this.gamesService = gamesService;
        this.achievementService = achievementService;
    }

    @GetMapping
    public ResponseEntity<List<GameDto>> getAllGames() {
        var games = gamesService.getAllGames();
        return ResponseEntity.ok(games.stream().map(GameDto::from).toList());
    }

    @GetMapping("/{gameId}")
    public ResponseEntity<GameDto> getGame(@PathVariable UUID gameId) {
        return ResponseEntity.ok(GameDto.from(gamesService.findGameById(new GameId(gameId))));
    }

    @GetMapping("/favorites")
    public ResponseEntity<List<UserFavorite>> getAllUserFavorites(@AuthenticationPrincipal Jwt token) {
        return ResponseEntity.ok(gamesService.getAllUserFavorites(new UserId(UUID.fromString(token.getSubject()))));
    }

    @PostMapping("/{gameId}/favorites")
    public void addUserFavorite(@AuthenticationPrincipal Jwt token, @PathVariable UUID gameId) {
        final UserFavorite userFavorite = new UserFavorite(
                new UserFavoriteId(UUID.randomUUID()),
                new GameId(gameId),
                new UserId(UUID.fromString(token.getSubject()))
        );

        gamesService.addUserFavorite(userFavorite);
    }

    @DeleteMapping("/{gameId}/favorites")
    public void  unFavoriteGame(@AuthenticationPrincipal Jwt token, @PathVariable UUID gameId) {
        gamesService.unFavoriteGame(new UserId(UUID.fromString(token.getSubject())),new GameId(gameId));
    }

    @GetMapping("{gameId}/startGame")
    public ResponseEntity<GameUrlDto> startGame(
            @AuthenticationPrincipal Jwt token,
            @PathVariable UUID gameId
    ) {
        Game game = gamesService.createLobby(new GameId(gameId), UserId.createFromString(token.getSubject()));
        return ResponseEntity.ok(GameUrlDto.fromDomain(game));
    }
    @GetMapping("/{gameId}/userAchievements")
    public ResponseEntity<List<UserAchievementDto>> getAllAchievementsByGameAndUser(
            @PathVariable UUID gameId,
            @AuthenticationPrincipal Jwt token
    ) {
        UserId userId= UserId.fromToken(token);
        GameId gamIdObj= new GameId(gameId);

        gamesService.findGameById(gamIdObj);//om te kijken dat de game wel bestaat

        List<UserAchievementDto> userAchievementDtos=
                achievementService.getAllAchievementsByGameAndUser(userId, gamIdObj);

        return ResponseEntity.ok(userAchievementDtos);
    }

}
