package be.kdg.platformbackend.statistics.api;

import be.kdg.platformbackend.statistics.api.dto.GameSessionStatisticDto;
import be.kdg.platformbackend.statistics.api.dto.GameTimePlayedDto;
import be.kdg.platformbackend.statistics.application.GameSessionService;
import be.kdg.platformbackend.user.domain.UserId;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/statistics")
public class GameSessionController {
    private final GameSessionService gameSessionService;

    public GameSessionController(GameSessionService gameSessionService) {
        this.gameSessionService = gameSessionService;
    }

    @GetMapping("/user/{userId}/game/{gameId}/time")
    public GameTimePlayedDto getGameTimePlayed(
            @PathVariable UUID userId,
            @PathVariable UUID gameId
            ){
        UserId uid = new UserId(userId);

        double hoursPlayed = gameSessionService.getTimePlayedPerGameForUser(uid, gameId);

        String gameName = gameSessionService.findGameNameByIdOptional(gameId);

        return new GameTimePlayedDto(gameId.toString(), gameName, hoursPlayed);

    }


}
