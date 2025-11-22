package be.kdg.keepdishesgoing.platformbackend.shop.api;

import be.kdg.keepdishesgoing.platformbackend.shop.api.dto.GameDto;
import be.kdg.keepdishesgoing.platformbackend.shop.application.GamesService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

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

}
