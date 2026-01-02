package be.kdg.platformbackend.statistics.application;

import be.kdg.platformbackend.shared.api.dto.GameSessionRegisterDto;
import be.kdg.platformbackend.shared.application.FacadeFindByIdOptionalUserService;
import be.kdg.platformbackend.shared.application.FacadeGameStatsAnalyticsSercice;
import be.kdg.platformbackend.shared.application.FacadeGamesService;
import be.kdg.platformbackend.shared.application.*;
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
import java.util.stream.Collectors;

@Service
@Transactional
public class GameSessionService {
    private static final UUID AI_BOT = UUID.fromString("00000000-0000-0000-0000-000000000002");

    private final GameSessionRepository gameSessionRepository;
    private final FacadeGamesService facadeGamesService;
    private final FacadeFindByIdOptionalUserService findByIdOptionalUserService;
    private final FacadeAchievementService achievementService ;
    private final FacadeUserAchievementService userAchievementService;
    private final FacadeUserService facadeUserService;
    private final FacadeGameStatsAnalyticsSercice gameStatsAnalyticsSercice;

    public GameSessionService(GameSessionRepository gameSessionRepository, FacadeGamesService facadeGamesService, FacadeFindByIdOptionalUserService findByIdOptionalUserService, FacadeAchievementService achievementService, FacadeUserAchievementService userAchievementService, FacadeUserService facadeUserService, FacadeGameStatsAnalyticsSercice gameStatsAnalyticsSercice) {
        this.gameSessionRepository = gameSessionRepository;
        this.facadeGamesService = facadeGamesService;
        this.findByIdOptionalUserService = findByIdOptionalUserService;
        this.achievementService = achievementService;
        this.userAchievementService = userAchievementService;
        this.facadeUserService = facadeUserService;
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

    public double getTimePlayedPerGameForUser(UserId userId, UUID gameId) {
        findByIdOptionalUserService.findByIdOptional(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("User " + userId + " not found"));

        List<GameSession> sessions =
                gameSessionRepository.findByGameIdAndParticipantId(
                        new GameId(gameId), userId);

        return getGameTimePlayed(sessions);
    }

    public GameSessionStatisticDto getGameSessionStatistics(UUID gameId, UserId userId) {
        List<GameSession> sessions =
                gameSessionRepository.findByGameIdAndParticipantId(
                        new GameId(gameId), userId);

        int totalSessions = sessions.size();
        int wins = 0, draws = 0;

        for (GameSession session : sessions) {
            if (session.getWinnerId() == null) draws++;
            else if (session.getWinnerId().equals(userId)) wins++;
        }

        int losses = totalSessions - wins - draws;

        Optional<LocalDateTime> lastPlayed = sessions.stream()
                .map(GameSession::getEndTime)
                .filter(Objects::nonNull)
                .max(Comparator.naturalOrder());

        double winPercentage =
                totalSessions > 0
                        ? (wins * 100.0) / totalSessions
                        : 0.0;

        double totalHoursPlayed = getGameTimePlayed(sessions);

        return new GameSessionStatisticDto(
                totalSessions,
                wins,
                losses,
                draws,
                lastPlayed.orElse(null),
                winPercentage,
                totalHoursPlayed
        );
    }

    public StatisticSummaryDto getStatisticsSummary(UserId userId) {
        findByIdOptionalUserService.findByIdOptional(userId)
                .orElseThrow(() -> new IllegalArgumentException("User " + userId.id() + " not found"));

        List<GameSession> sessions = gameSessionRepository.findByParticipantId(userId);
        List<GameId> userGameIds = facadeUserService.getOwnedGamesForUser(userId);
        List<Game> userGames = facadeGamesService.getAllGamesByIds(userGameIds);

        Map<GameId, List<GameSession>> sessionsByGame = sessions.stream()
                .collect(Collectors.groupingBy(GameSession::getGameId));

        List<StatisticSummaryDto.GameStatisticDto> gameStatistics = userGames.stream()
                .map(game -> {
                    GameId gameId = game.getId();
                    List<GameSession> gameSessions = sessionsByGame.getOrDefault(gameId, List.of());

                    String lastPlayed = gameSessions.stream()
                            .map(GameSession::getEndTime)
                            .max(LocalDateTime::compareTo)
                            .map(LocalDateTime::toString)
                            .orElse(null);

                    int unlocked = userAchievementService.getTotalAchievementsByUserAndGameId(userId, gameId);
                    int totalCount = achievementService.getTotalCount(gameId);
                    int completion = totalCount > 0 ? (unlocked * 100 / totalCount) : 0;

                    double hoursPlayed = getTimePlayedPerGameForUser(userId, gameId.id());

                    return new StatisticSummaryDto.GameStatisticDto(
                            gameId.id().toString(),
                            completion,
                            lastPlayed,
                            hoursPlayed,
                            totalCount,
                            unlocked
                    );
                })
                .toList();

        double totalHoursPlayed = sessions.stream()
                .mapToDouble(s -> Duration.between(s.getStartTime(), s.getEndTime()).toMinutes() / 60.0)
                .sum();
        // hoogste winrate game ophalen
        StatisticSummaryDto.GameWinLossDto highestWinLossGame = getHighestWinLossGame(userId, sessionsByGame);

        int totalUnlocked = gameStatistics.stream().mapToInt(StatisticSummaryDto.GameStatisticDto::unlockedAchievements).sum();
        int totalAchievements = gameStatistics.stream().mapToInt(StatisticSummaryDto.GameStatisticDto::totalAchievements).sum();

        double totalHoursPlayedAllGames = getTotalTimePlayedForAllGames(userId);

        double averageHoursPlayed = getAvergageTimePlayed(userId);

        double totalDaysPlayed = getTotalDaysPlayed(userId);

        long distinctGamesLast50Sessions = getDistinctGamesPlayedInLast50Sessions(userId);

        return new StatisticSummaryDto(
                sessions.size(),
                totalHoursPlayed,
                totalUnlocked,
                totalAchievements,
                gameStatistics,
                totalHoursPlayedAllGames,
                averageHoursPlayed,
                totalDaysPlayed,
                highestWinLossGame,
                distinctGamesLast50Sessions

        );
    }

    public String findGameNameByIdOptional(UUID gameId) {
        Game game= facadeGamesService.findGameByIdOptional(
                new GameId(gameId)).orElseThrow(()
                -> new IllegalArgumentException("GameId " + gameId + " not found"));
        return game.getName();
    }

    private double getGameTimePlayed(List<GameSession> sessions) {
        return sessions.stream()
                .filter(s -> s.getStartTime() != null && s.getEndTime() != null)
                .mapToDouble(s ->
                        Duration.between(s.getStartTime(), s.getEndTime())
                                .toMinutes() / 60.0
                )
                .sum();
    }

    private double getTotalTimePlayedForAllGames(UserId userId) {
        findByIdOptionalUserService.findByIdOptional(userId)
                .orElseThrow(() -> new IllegalArgumentException("User " + userId + " not found"));

        List<GameSession> sessions = gameSessionRepository.findByParticipantId(userId);

        return getGameTimePlayed(sessions);
    }

    private double getTotalDaysPlayed(UserId userId) {
        List<GameSession> allUserSessions =
                gameSessionRepository.findByParticipantId(userId);


        return allUserSessions.stream()
                .filter(s -> s.getStartTime() != null && s.getEndTime() != null)
                .map(s -> s.getStartTime().toLocalDate())
                .distinct()
                .count();
    }

    private double getAvergageTimePlayed(UserId userId) {

        List<GameSession> allUserSessions =
                gameSessionRepository.findByParticipantId(userId);

        double totalHoursAllGames = getGameTimePlayed(allUserSessions);

        double totalPlayDays = getTotalDaysPlayed(userId);

        return totalPlayDays > 0 ? totalHoursAllGames / totalPlayDays : 0.0;
    }

    private StatisticSummaryDto.GameWinLossDto getHighestWinLossGame(
            UserId userId,
            Map<GameId, List<GameSession>> sessionsByGame
    ) {
        return sessionsByGame.entrySet().stream()
                .map(entry -> {
                    GameId gameId = entry.getKey();
                    List<GameSession> gameSessions = entry.getValue();

                    int wins = 0;
                    int losses = 0;

                    for (GameSession s : gameSessions) {
                        if (s.getWinnerId() != null) {
                            if (s.getWinnerId().equals(userId)) {
                                wins++;
                            } else {
                                losses++;
                            }
                        }
                    }

                    double ratio = losses > 0 ? (double) wins / losses : wins;

                    String gameName = facadeGamesService.findGameByIdOptional(gameId)
                            .map(Game::getName)
                            .orElse("Unknown");

                    return new StatisticSummaryDto.GameWinLossDto(
                            gameId.id().toString(),
                            gameName,
                            ratio
                    );
                })
                .max(Comparator.comparingDouble(StatisticSummaryDto.GameWinLossDto::winLossRatio))
                .orElse(null);
    }

    public long getDistinctGamesPlayedInLast50Sessions(UserId userId) {
        findByIdOptionalUserService.findByIdOptional(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("User " + userId + " not found"));

        return gameSessionRepository.findByParticipantId(userId).stream()
                .filter(s -> s.getEndTime() != null) // enkel afgeronde sessies
                .sorted(Comparator.comparing(GameSession::getEndTime).reversed())
                .limit(50)
                .map(GameSession::getGameId)
                .distinct()
                .count();
    }
}
