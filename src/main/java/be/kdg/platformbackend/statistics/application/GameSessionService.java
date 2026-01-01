package be.kdg.platformbackend.statistics.application;

import be.kdg.platformbackend.shared.api.dto.GameSessionRegisterDto;
import be.kdg.platformbackend.shared.application.FacadeFindByIdOptionalUserService;
import be.kdg.platformbackend.shared.application.FacadeGameStatsAnalyticsSercice;
import be.kdg.platformbackend.shared.application.FacadeGamesService;
import be.kdg.platformbackend.shop.domain.game.Game;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.statistics.domain.GameSession;
import be.kdg.platformbackend.statistics.domain.GameSessionRepository;
import be.kdg.platformbackend.statistics.domain.SessionId;
import be.kdg.platformbackend.user.domain.UserId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class GameSessionService {
    private final GameSessionRepository gameSessionRepository;
    private final FacadeGamesService facadeGamesService;
    private final FacadeFindByIdOptionalUserService findByIdOptionalUserService;
    private final FacadeGameStatsAnalyticsSercice gameStatsAnalyticsSercice;

    public GameSessionService(GameSessionRepository gameSessionRepository, FacadeGamesService facadeGamesService, FacadeFindByIdOptionalUserService findByIdOptionalUserService,FacadeGameStatsAnalyticsSercice gameStatsAnalyticsSercice) {
        this.gameSessionRepository = gameSessionRepository;
        this.facadeGamesService = facadeGamesService;
        this.findByIdOptionalUserService = findByIdOptionalUserService;
        this.gameStatsAnalyticsSercice = gameStatsAnalyticsSercice;
    }

    public void createGameSession(GameSessionRegisterDto dto) {
        GameSession gameSession = gameSessionRepository.findById(new SessionId(dto.gameSessionId()))
                .orElseGet(() -> {
                    Game foundGame = (dto.gameId() != null)
                            ? facadeGamesService.findGameByIdOptional(new GameId(dto.gameId()))
                            .orElseGet(() -> facadeGamesService.findGameByNameOptional(dto.gameName())
                                    .orElseThrow(() -> new IllegalArgumentException("Game not found")))
                            : facadeGamesService.findGameByNameOptional(dto.gameName())
                            .orElseThrow(() -> new IllegalArgumentException("Game name missing or not found"));

                    return new GameSession(
                            new SessionId(dto.gameSessionId()),
                            foundGame.getId(),
                            new ArrayList<>(),
                            dto.startTime() != null ? LocalDateTime.parse(dto.startTime()) : LocalDateTime.now(),
                            null,
                            null,
                            dto.status()
                    );
                });

        if (dto.playerIds() != null && !dto.playerIds().isEmpty()) {
            List<UserId> validatedParticipants = dto.playerIds().stream()
                    .map(uuid -> {
                        UserId uid = new UserId(uuid);
                        findByIdOptionalUserService.findByIdOptional(uid)
                                .orElseThrow(() -> new IllegalArgumentException("User " + uuid + " not found"));
                        return uid;
                    }).toList();
            gameSession.updateParticipants(validatedParticipants);
        }

        if (dto.endTime() != null) {
            gameSession.endSession(LocalDateTime.parse(dto.endTime()));
        }

        if (dto.status() != null) {
            gameSession.updateStatus(dto.status());
        }

        if (dto.winnerPlayerId() != null) {
            gameSession.assignWinner(new UserId(dto.winnerPlayerId()));
        }

        if (dto.gameId() != null && dto.playerIds() != null && !dto.playerIds().isEmpty()) {
            dto.playerIds().forEach(u ->
                    gameStatsAnalyticsSercice.sendGameStatsToAnalyticsPlatform(
                            u.toString(),
                            dto.gameId().toString(),
                            dto.gameName(),
                            dto.gameSessionId().toString(),
                            dto.status(),
                            LocalDateTime.parse(dto.startTime()),
                            LocalDateTime.parse(dto.endTime())
                    )
            );
        }
        gameSessionRepository.save(gameSession);
    }
}
