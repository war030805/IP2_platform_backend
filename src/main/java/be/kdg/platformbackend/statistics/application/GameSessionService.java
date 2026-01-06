package be.kdg.platformbackend.statistics.application;

import be.kdg.platformbackend.shared.api.dto.GameSessionRegisterDto;
import be.kdg.platformbackend.shared.application.FacadeFindByIdOptionalUserService;
import be.kdg.platformbackend.shared.application.FacadeGameStatsAnalyticsSercice;
import be.kdg.platformbackend.shared.application.FacadeGamesService;
import be.kdg.platformbackend.shared.application.*;
import be.kdg.platformbackend.shop.domain.game.Game;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.statistics.api.dto.GameSessionStatisticDto;
import be.kdg.platformbackend.statistics.api.dto.ProfileStatisticDto;
import be.kdg.platformbackend.statistics.api.dto.StatisticSummaryDto;
import be.kdg.platformbackend.statistics.domain.GameSession;
import be.kdg.platformbackend.statistics.domain.GameSessionRepository;
import be.kdg.platformbackend.statistics.domain.SessionId;
import be.kdg.platformbackend.user.domain.User;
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
                            gameSession.getStartTime(),
                            gameSession.getEndTime()
                    )
            );
        }
        gameSessionRepository.save(gameSession);
    }

    private GameSessionStatisticDto calculateGameSessionStats(UserId userId, List<GameSession> sessions) {
        int totalSessions = sessions.size();
        int wins = 0;
        int draws = 0;

        for (GameSession session : sessions) {
            if (session.getWinnerId() == null) draws++;
            else if (session.getWinnerId().equals(userId)) wins++;
        }

        int losses = totalSessions - wins - draws;

        Optional<LocalDateTime> lastPlayed = sessions.stream()
                .map(GameSession::getEndTime)
                .filter(Objects::nonNull)
                .max(Comparator.naturalOrder());

        double winPercentage = totalSessions > 0 ? (wins * 100.0) / totalSessions : 0.0;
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
        List<GameSession> sessions = gameSessionRepository.findByGameIdAndParticipantId(new GameId(gameId), userId);
        return calculateGameSessionStats(userId, sessions);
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
                    List<GameSession> gameSessions = sessionsByGame.getOrDefault(game.getId(), List.of());

                    GameSessionStatisticDto stats = calculateGameSessionStats(userId, gameSessions);

                    return new StatisticSummaryDto.GameStatisticDto(
                            game.getId().id().toString(),
                            (int) calculateCompletion(userId, game.getId()),
                            stats.lastPlayed() != null ? stats.lastPlayed().toString() : null,
                            stats.totalHoursPlayed(),
                            achievementService.getTotalCount(game.getId()),
                            userAchievementService.getTotalAchievementsByUserAndGameId(userId, game.getId()),
                            stats.totalWins(),
                            stats.totalLosses(),
                            stats.totalDraws()
                    );
                })
                .toList();

        double totalHoursPlayed = getGameTimePlayed(sessions);
        StatisticSummaryDto.GameWinLossDto highestWinLossGame = getHighestWinLossGame(userId, sessionsByGame);

        long distinctGamesLast50Sessions = getDistinctGamesPlayedInLast50Sessions(userId);


        return new StatisticSummaryDto(
                sessions.size(),
                totalHoursPlayed,
                gameStatistics.stream().mapToInt(StatisticSummaryDto.GameStatisticDto::unlockedAchievements).sum(),
                gameStatistics.stream().mapToInt(StatisticSummaryDto.GameStatisticDto::totalAchievements).sum(),
                gameStatistics,
                totalHoursPlayed,
                getAvergageTimePlayed(userId),
                getTotalDaysPlayed(userId),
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
                    double ratio = getRatio(userId, entry);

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

    private static double getRatio(UserId userId, Map.Entry<GameId, List<GameSession>> entry) {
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

        return losses > 0 ? (double) wins / losses : wins;
    }

    public ProfileStatisticDto getProfileStatistic(UserId userId, UserId loggedInUserId) {
        User user = findByIdOptionalUserService.findByIdOptional(userId)
                .orElseThrow(() -> new IllegalArgumentException("User " + userId.id() + " not found"));

        findByIdOptionalUserService.findByIdOptional(loggedInUserId)
                .orElseThrow(() -> new IllegalArgumentException("User " + loggedInUserId.id() + " not found"));

        if (!userId.equals(loggedInUserId) && !user.getProfileVisibilitySettings().canSeeStatisticsAsFriends()) {
            return new ProfileStatisticDto(
                    0.0,
                    null,
                    0.0,
                    0
            );
        }

        List<GameSession> sessions = gameSessionRepository.findByParticipantId(userId);
        List<GameId> ownedGameIds = facadeUserService.getOwnedGamesForUser(userId);

        UUID mostPlayedGameId = sessions.stream()
                .collect(Collectors.groupingBy(GameSession::getGameId, Collectors.summingDouble(s ->
                        Duration.between(s.getStartTime(), s.getEndTime()).toMinutes() / 60.0)))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(entry -> entry.getKey().id())
                .orElse(null);

        double avgCompletion = ownedGameIds.stream()
                .mapToDouble(gameId -> calculateCompletion(userId, gameId))
                .average()
                .orElse(0.0);

        return new ProfileStatisticDto(
                getGameTimePlayed(sessions),
                mostPlayedGameId,
                avgCompletion,
                ownedGameIds.size()
        );
    }

    private double calculateCompletion(UserId userId, GameId gameId) {
        int unlocked = userAchievementService.getTotalAchievementsByUserAndGameId(userId, gameId);
        int totalCount = achievementService.getTotalCount(gameId);
        return totalCount > 0 ? (unlocked * 100.0 / totalCount) : 0.0;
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
