package be.kdg.keepdishesgoing.platformbackend.shop.api;

import be.kdg.keepdishesgoing.platformbackend.shop.api.dto.GameDto;
import be.kdg.keepdishesgoing.platformbackend.shop.application.GamesService;
import be.kdg.keepdishesgoing.platformbackend.shop.domain.UserFavorite;
import be.kdg.keepdishesgoing.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.keepdishesgoing.platformbackend.shop.domain.identifiers.UserFavoriteId;
import be.kdg.keepdishesgoing.platformbackend.user.application.UserService;
import be.kdg.keepdishesgoing.platformbackend.user.domain.UserId;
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
    private final UserService userService;

    public GamesController(GamesService gamesService, UserService userService) {
        this.gamesService = gamesService;
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<List<GameDto>> getAllGames() {
        var games = gamesService.getAllGames();
        return ResponseEntity.ok(games.stream().map(GameDto::from).toList());
    }

    @GetMapping("/favorites")//todo: Validate User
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

    @DeleteMapping("/favorites/{userFavoriteId}")
    public void  unFavoriteGame(@AuthenticationPrincipal Jwt token, @PathVariable UUID userFavoriteId) {
        gamesService.unFavoriteGame(new UserId(UUID.fromString(token.getSubject())),new UserFavoriteId(userFavoriteId));
    }


}
