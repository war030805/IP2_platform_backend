package be.kdg.platformbackend.statistics.api;

import be.kdg.platformbackend.statistics.api.dto.GameSessionStatisticDto;
import be.kdg.platformbackend.statistics.api.dto.ProfileStatisticDto;
import be.kdg.platformbackend.statistics.api.dto.StatisticSummaryDto;
import be.kdg.platformbackend.statistics.application.GameSessionService;
import be.kdg.platformbackend.user.domain.UserId;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/gameSessions")
public class GameSessionController {
    private final GameSessionService gameSessionService;

    public GameSessionController(GameSessionService gameSessionService) {
        this.gameSessionService = gameSessionService;
    }

    @GetMapping("/statistic/{gameId}")
    public ResponseEntity<GameSessionStatisticDto> getGameSessionStatistic(
            @PathVariable UUID gameId,
            @AuthenticationPrincipal Jwt token
    ) {
        UserId userId = UserId.fromToken(token);
        GameSessionStatisticDto statisticDto = gameSessionService.getGameSessionStatistics(gameId, userId);
        return ResponseEntity.ok(statisticDto);
    }

    @GetMapping("/statistic/summary")
    public ResponseEntity<StatisticSummaryDto> getGameSessionSummaryStatistic(
            @AuthenticationPrincipal Jwt token
    ) {
        UserId userId = UserId.fromToken(token);
        StatisticSummaryDto statisticDto = gameSessionService.getStatisticsSummary(userId);
        return ResponseEntity.ok(statisticDto);
    }

    @GetMapping("/statistic/profile/{userId}")
    public ResponseEntity<ProfileStatisticDto> getProfileGameSessionSummaryStatistic(
            @PathVariable UUID userId,
            @AuthenticationPrincipal Jwt token
    ) {
        UserId loggedInUuserId = UserId.fromToken(token);
        ProfileStatisticDto statisticDto = gameSessionService.getProfileStatistic(new UserId(userId), loggedInUuserId);
        return ResponseEntity.ok(statisticDto);
    }
}
