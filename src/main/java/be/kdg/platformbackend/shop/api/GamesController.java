package be.kdg.platformbackend.shop.api;

import be.kdg.platformbackend.shop.api.dto.AchievementDto;
import be.kdg.platformbackend.shop.api.dto.GameDto;
import be.kdg.platformbackend.shop.application.AchievementService;
import be.kdg.platformbackend.shop.application.GamesService;
import be.kdg.platformbackend.shop.application.RecommendationsService;
import be.kdg.platformbackend.shop.domain.game.Achievement;
import be.kdg.platformbackend.shop.domain.game.Game;
import be.kdg.platformbackend.shop.domain.identifiers.AchievementId;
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
@RequestMapping("/api/games")
public class GamesController {
    private final GamesService gamesService;
    private final AchievementService achievementService;
    private final RecommendationsService recommendationsService;

    public GamesController(GamesService gamesService, AchievementService achievementService, RecommendationsService recommendationsService) {
        this.gamesService = gamesService;
        this.achievementService = achievementService;
        this.recommendationsService = recommendationsService;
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

    @GetMapping("/{gameId}/achievements")
    public ResponseEntity<List<AchievementDto>> getAllAchievementsByGameId(
            @PathVariable UUID gameId
    ) {
        GameId gamIdObj= new GameId(gameId);

        gamesService.findGameById(gamIdObj);//om te kijken dat de game wel bestaat

        List<AchievementDto> dtos = achievementService.getAllAchievementsByGame(gamIdObj)
                .stream()
                .map(AchievementDto::fromDomain)
                .toList();

        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{achievementId}/achievement")
    public ResponseEntity<AchievementDto> getAchievement(
            @PathVariable UUID achievementId
    ) {

        Achievement achievement= achievementService.getAchievementById(new AchievementId(achievementId));

        return ResponseEntity.ok(AchievementDto.fromDomain(achievement));
    }

    @GetMapping("/reccomendations")
    public ResponseEntity<List<GameDto>> getRecommendations(
            @AuthenticationPrincipal Jwt token
    ) {
        List<Game> games= recommendationsService.getRecommendationsForUser(UserId.fromToken(token));

        return ResponseEntity.ok(
                games.stream()
                        .map(GameDto::from)
                        .toList()
        );
    }

}
