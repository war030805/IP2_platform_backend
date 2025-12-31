package be.kdg.platformbackend.statistics.application;

import be.kdg.platformbackend.shared.api.dto.GameSessionRegisterDto;
import be.kdg.platformbackend.shared.application.FacadeFindByIdOptionalUserService;
import be.kdg.platformbackend.shared.application.FacadeGamesService;
import be.kdg.platformbackend.shop.domain.game.Game;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.statistics.api.dto.GameSessionStatisticDto;
import be.kdg.platformbackend.statistics.api.dto.StatisticSummaryDto;
import be.kdg.platformbackend.statistics.domain.GameSession;
import be.kdg.platformbackend.statistics.domain.GameSessionRepository;
import be.kdg.platformbackend.statistics.domain.SessionId;
import be.kdg.platformbackend.user.domain.UserId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

@Service
@Transactional
public class GameSessionService {
    private static final UUID AI_BOT = UUID.fromString("00000000-0000-0000-0000-000000000002");

    private final GameSessionRepository gameSessionRepository;
    private final FacadeGamesService facadeGamesService;
    private final FacadeFindByIdOptionalUserService findByIdOptionalUserService;

    public GameSessionService(GameSessionRepository gameSessionRepository, FacadeGamesService facadeGamesService, FacadeFindByIdOptionalUserService findByIdOptionalUserService) {
        this.gameSessionRepository = gameSessionRepository;
        this.facadeGamesService = facadeGamesService;
        this.findByIdOptionalUserService = findByIdOptionalUserService;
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
                    .filter(uuid -> !AI_BOT.equals(uuid))
                    .map(uuid -> {
                        UserId uid = new UserId(uuid);
                        findByIdOptionalUserService.findByIdOptional(uid)
                                .orElseThrow(() -> new IllegalArgumentException("User " + uuid + " not found"));
                        return uid;
                    })
                    .toList();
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

        gameSessionRepository.save(gameSession);
    }

    public GameSessionStatisticDto getGameSessionStatistics(UUID gameId, UserId userId) {
        List<GameSession> sessions = gameSessionRepository.findByGameIdAndParticipantId(new GameId(gameId), userId);

        int totalSessions = sessions.size();
        int wins = 0, draws = 0;

        double totalHoursPlayed = 0.0;

        for (GameSession session : sessions) {
            if (session.getWinnerId() == null) draws++;
            else if (session.getWinnerId().equals(userId)) wins++;

            if (session.getStartTime() != null && session.getEndTime() != null) {
                totalHoursPlayed += Duration.between(session.getStartTime(), session.getEndTime()).toMinutes() / 60.0;
            }
        }

        int losses = totalSessions - wins - draws;

        Optional<LocalDateTime> lastPlayed = sessions.stream()
                .map(GameSession::getEndTime)
                .max(Comparator.naturalOrder());

        return new GameSessionStatisticDto(totalSessions, wins, losses, draws, lastPlayed.orElse(null), totalHoursPlayed);
    }

    public StatisticSummaryDto getStatisticsSummary(UserId userId) {
        findByIdOptionalUserService.findByIdOptional(userId)
                .orElseThrow(() -> new IllegalArgumentException("User " + userId.id() + " not found"));
        List<GameSession> sessions = gameSessionRepository.findByParticipantId(userId);
        Set<GameId> uniqueGames = new HashSet<>();
        for (GameSession session : sessions) {
            uniqueGames.add(session.getGameId());
        }
        return null;
//        return new StatisticSummaryDto(sessions.size(), uniqueGames.size());
    }
}
