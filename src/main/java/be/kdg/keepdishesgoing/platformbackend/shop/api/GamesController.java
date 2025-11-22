package be.kdg.keepdishesgoing.platformbackend.shop.api;

import be.kdg.keepdishesgoing.platformbackend.shop.api.dto.GameDto;
import be.kdg.keepdishesgoing.platformbackend.shop.application.GamesService;
import be.kdg.keepdishesgoing.platformbackend.shop.domain.UserFavorite;
import be.kdg.keepdishesgoing.platformbackend.user.domain.UserId;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/games")
public class GamesController {
    private final GamesService gamesService;

    public GamesController(GamesService gamesService) {
        this.gamesService = gamesService;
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

}
