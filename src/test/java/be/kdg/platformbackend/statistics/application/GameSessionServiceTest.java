package be.kdg.platformbackend.statistics.application;

import be.kdg.platformbackend.shared.api.dto.GameSessionRegisterDto;
import be.kdg.platformbackend.shared.application.FacadeFindByIdOptionalUserService;
import be.kdg.platformbackend.shared.application.FacadeGamesService;
import be.kdg.platformbackend.shared.application.FacadeUserService;
import be.kdg.platformbackend.shop.application.AchievementService;
import be.kdg.platformbackend.shop.domain.game.*;
import be.kdg.platformbackend.shop.domain.identifiers.AchievementId;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.statistics.api.dto.ProfileStatisticDto;
import be.kdg.platformbackend.statistics.api.dto.StatisticSummaryDto;
import be.kdg.platformbackend.statistics.domain.GameSession;
import be.kdg.platformbackend.statistics.domain.GameSessionRepository;
import be.kdg.platformbackend.statistics.domain.GameSessionStatus;
import be.kdg.platformbackend.statistics.domain.SessionId;
import be.kdg.platformbackend.user.application.UserAchievementService;
import be.kdg.platformbackend.user.domain.ProfileVisibilitySettings;
import be.kdg.platformbackend.user.domain.User;
import be.kdg.platformbackend.user.domain.UserId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GameSessionServiceTest {
    @Mock
    private GameSessionRepository gameSessionRepository;

    @Mock
    private FacadeGamesService facadeGamesService;

    @Mock
    private FacadeFindByIdOptionalUserService findByIdOptionalUserService;

    @Mock
    private FacadeUserService facadeUserService;

    @Mock
    private UserAchievementService userAchievementService;

    @Mock
    private AchievementService achievementService;

    @InjectMocks
    private GameSessionService gameSessionService;

    private UUID sessionId;
    private UUID gameId;
    private UUID userId;

    private SessionId sessionIdentifier;
    private UserId userIdentifier;
    private GameId gameIdentifier;

    @BeforeEach
    void setUp() {
        sessionId = UUID.randomUUID();
        gameId = UUID.randomUUID();
        userId = UUID.randomUUID();

        sessionIdentifier = new SessionId(sessionId);
        userIdentifier = new UserId(userId);
        gameIdentifier = new GameId(gameId);
    }

    @Test
    void createGameSession_whenSessionDoesNotExist_createsAndSavesNewSession() {
        // Arrange
        GameSessionRegisterDto dto = new GameSessionRegisterDto(
                sessionId,
                null,
                "Chess",
                List.of(userId),
                "2025-12-29T10:00:00",
                null,
                null,
                GameSessionStatus.STARTED
        );

        Game game = mock(Game.class);
        when(game.getId()).thenReturn(gameIdentifier);

        when(gameSessionRepository.findById(sessionIdentifier)).thenReturn(Optional.empty());
        when(facadeGamesService.findGameByNameOptional("Chess")).thenReturn(Optional.of(game));
        when(findByIdOptionalUserService.findByIdOptional(userIdentifier)).thenReturn(Optional.of(mock(User.class)));

        // Act
        gameSessionService.createGameSession(dto);

        // Assert
        ArgumentCaptor<GameSession> captor = ArgumentCaptor.forClass(GameSession.class);
        verify(gameSessionRepository).save(captor.capture());
        GameSession savedSession = captor.getValue();
        assertNotNull(savedSession);
        verify(facadeGamesService).findGameByNameOptional("Chess");
    }

    @Test
    void createGameSession_whenSessionExists_updatesExistingSession() {
        // Arrange
        GameSessionRegisterDto dto = new GameSessionRegisterDto(
                sessionId,
                null,
                "Chess",
                List.of(userId),
                null,
                "2025-12-29T11:00:00",
                userId,
                GameSessionStatus.COMPLETED
        );

        GameSession existingSession = mock(GameSession.class);
        when(gameSessionRepository.findById(sessionIdentifier)).thenReturn(Optional.of(existingSession));
        when(findByIdOptionalUserService.findByIdOptional(userIdentifier)).thenReturn(Optional.of(mock(User.class)));

        // Act
        gameSessionService.createGameSession(dto);

        // Assert
        verify(existingSession).endSession(LocalDateTime.parse("2025-12-29T11:00:00"));
        verify(existingSession).assignWinner(userIdentifier);
        verify(gameSessionRepository).save(existingSession);
        verify(facadeGamesService, never()).findGameByNameOptional("Chess");
    }

    @Test
    void createGameSession_whenGameNotFound_throwsException() {
        // Arrange
        GameSessionRegisterDto dto = new GameSessionRegisterDto(
                sessionId,
                null,
                "NonExistingGame",
                null,
                null,
                null,
                null,
                GameSessionStatus.STARTED
        );

        // Act & Assert
        when(gameSessionRepository.findById(sessionIdentifier)).thenReturn(Optional.empty());
        when(facadeGamesService.findGameByNameOptional("NonExistingGame")).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> gameSessionService.createGameSession(dto));
        verify(gameSessionRepository, never()).save(any());
    }

    @Test
    void createGameSession_whenUserNotFound_throwsException() {
        // Arrange
        UUID unknownUserId = UUID.randomUUID();
        UserId unknownUserIdentifier = new UserId(unknownUserId);

        GameSessionRegisterDto dto = new GameSessionRegisterDto(
                sessionId,
                null,
                "Chess",
                List.of(unknownUserId),
                null,
                null,
                null,
                GameSessionStatus.STARTED
        );

        // Act & Assert
        Game game = mock(Game.class);
        when(game.getId()).thenReturn(gameIdentifier);
        when(gameSessionRepository.findById(sessionIdentifier)).thenReturn(Optional.empty());
        when(facadeGamesService.findGameByNameOptional("Chess")).thenReturn(Optional.of(game));
        when(findByIdOptionalUserService.findByIdOptional(unknownUserIdentifier)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> gameSessionService.createGameSession(dto));
        verify(gameSessionRepository, never()).save(any());
    }

    @Test
    void createGameSession_gameIdProvidedButNotFound_fallsBackToGameName() {
        // Arrange
        GameSessionRegisterDto dto = new GameSessionRegisterDto(
                sessionId,
                gameId,
                "Chess",
                null,
                null,
                null,
                null,
                GameSessionStatus.STARTED
        );

        Game game = mock(Game.class);
        when(game.getId()).thenReturn(gameIdentifier);
        when(gameSessionRepository.findById(sessionIdentifier)).thenReturn(Optional.empty());
        when(facadeGamesService.findGameByIdOptional(gameIdentifier)).thenReturn(Optional.empty());
        when(facadeGamesService.findGameByNameOptional("Chess")).thenReturn(Optional.of(game));

        // Act
        gameSessionService.createGameSession(dto);

        // Assert
        verify(gameSessionRepository).save(any(GameSession.class));
        verify(facadeGamesService).findGameByIdOptional(gameIdentifier);
        verify(facadeGamesService).findGameByNameOptional("Chess");
    }

    @Test
    void findGameNameByIdOptional_returnsName() {
        // Arrange
        UUID gameId = UUID.randomUUID();
        Game game = mock(Game.class);
        when(game.getName()).thenReturn("Chess");
        when(facadeGamesService.findGameByIdOptional(new GameId(gameId))).thenReturn(Optional.of(game));

        // Act
        String name = gameSessionService.findGameNameByIdOptional(gameId);

        // Assert
        assertEquals("Chess", name);
        verify(facadeGamesService, times(1)).findGameByIdOptional(new GameId(gameId));
    }


    @Test
    void findGameNameByIdOptional_gameNotFound_throwsException() {
        // Arrange
        UUID gameId = UUID.randomUUID();
        when(facadeGamesService.findGameByIdOptional(new GameId(gameId))).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                gameSessionService.findGameNameByIdOptional(gameId));

        assertTrue(ex.getMessage().contains("not found"));
        verify(facadeGamesService, times(1)).findGameByIdOptional(new GameId(gameId));
    }

    @Test
    void getTimePlayedPerGameForUser_returnsTotalHours() {
        // Arrange
        UUID gameId = UUID.randomUUID();

        when(findByIdOptionalUserService.findByIdOptional(userIdentifier)).thenReturn(Optional.of(mock(User.class)));

        GameSession session1 = mock(GameSession.class);
        when(session1.getStartTime()).thenReturn(LocalDateTime.of(2026, 1, 1, 10, 0));
        when(session1.getEndTime()).thenReturn(LocalDateTime.of(2026, 1, 1, 11, 0));

        GameSession session2 = mock(GameSession.class);
        when(session2.getStartTime()).thenReturn(LocalDateTime.of(2026, 1, 1, 12, 0));
        when(session2.getEndTime()).thenReturn(LocalDateTime.of(2026, 1, 1, 13, 30));

        when(gameSessionRepository.findByGameIdAndParticipantId(new GameId(gameId), userIdentifier))
                .thenReturn(List.of(session1, session2));

        // Act
        double hours = gameSessionService.getTimePlayedPerGameForUser(userIdentifier, gameId);

        // Assert
        // session1 = 1h, session2 = 1.5h => totaal 2.5h
        assertEquals(2.5, hours, 0.001);
    }

    @Test
    void getTimePlayedPerGameForUser_userNotFound_throwsException() {
        // Arrange
        UUID gameId = UUID.randomUUID();
        UserId unknownUser = new UserId(UUID.randomUUID());

        when(findByIdOptionalUserService.findByIdOptional(unknownUser)).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                gameSessionService.getTimePlayedPerGameForUser(unknownUser, gameId));

        assertTrue(ex.getMessage().contains("not found"));
    }

    @Test
    void getGameSessionStatistics_ShouldCalculateCorrectStats() {
        // Arrange
        UserId opponentId = new UserId(UUID.randomUUID());
        List<UserId> participants = List.of(new UserId(userId), opponentId);

        GameSession s1 = new GameSession(
                new SessionId(UUID.randomUUID()),
                new GameId(gameId),
                participants,
                LocalDateTime.now().minusHours(2),
                LocalDateTime.now().minusHours(1),
                new UserId(userId),
                GameSessionStatus.COMPLETED
        );

        GameSession s2 = new GameSession(
                new SessionId(UUID.randomUUID()),
                new GameId(gameId),
                participants,
                LocalDateTime.now().minusHours(4),
                LocalDateTime.now().minusHours(3),
                null,
                GameSessionStatus.COMPLETED
        );

        when(gameSessionRepository.findByGameIdAndParticipantId(new GameId(gameId), new UserId(userId)))
                .thenReturn(List.of(s1, s2));

        // Act
        var result = gameSessionService.getGameSessionStatistics(gameId, new UserId(userId));

        // Assert
        assertEquals(2, result.totalGamesPlayed());
        assertEquals(1, result.totalWins());
        assertEquals(1, result.totalDraws());
        assertEquals(0, result.totalLosses());
    }

    @Test
    void getStatisticsSummary_ShouldHandleComplexGameObjectsAndCalculateCorrectly() {
        // Arrange
        UserId userId = new UserId(UUID.randomUUID());
        GameId gameId = new GameId(UUID.randomUUID());

        Achievement ach1 = new Achievement(new AchievementId(UUID.randomUUID()), gameId, "First Win", "Win your first match", 1, 10, AchievementType.DEFAULT);
        Achievement ach2 = new Achievement(new AchievementId(UUID.randomUUID()), gameId, "Veteran", "Play 100 hours", 100, 50, AchievementType.DEFAULT);

        Game myGame = new Game(
                gameId, "Epic Quest", "Description", "image.png",
                List.of(GameGenre.ACTION), 5, GameStatus.AVAILABLE,
                new Money(BigDecimal.valueOf(59.99)),
                null, "url", "url", 4, 1,
                List.of(ach1, ach2) // 3 achievements
        );

        when(findByIdOptionalUserService.findByIdOptional(userId)).thenReturn(Optional.of(mock(User.class)));
        when(facadeUserService.getOwnedGamesForUser(userId)).thenReturn(List.of(gameId));
        when(facadeGamesService.getAllGamesByIds(any())).thenReturn(List.of(myGame));

        LocalDateTime now = LocalDateTime.now();
        GameSession session = new GameSession(
                new SessionId(UUID.randomUUID()), gameId, List.of(userId),
                now.minusMinutes(90), now,
                null, GameSessionStatus.COMPLETED
        );
        when(gameSessionRepository.findByParticipantId(userId)).thenReturn(List.of(session));

        when(achievementService.getTotalCount(gameId)).thenReturn(myGame.getAchievements().size());
        when(userAchievementService.getTotalAchievementsByUserAndGameId(userId, gameId)).thenReturn(1);

        // Act
        StatisticSummaryDto result = gameSessionService.getStatisticsSummary(userId);

        // Assert
        assertAll(
                () -> assertEquals(1.5, result.totalHoursPlayed()),
                () -> assertEquals(1, result.totalAchievementsUnlocked()),
                () -> assertEquals(2, result.totalAchievements()),
                () -> {
                    var stats = result.games().getFirst();
                    assertEquals(50, stats.completion());
                    assertEquals(gameId.id().toString(), stats.gameId());
                }
        );
    }

    @Test
    void getProfileStatistic_ShouldReturnEmptyDto_WhenPrivacyRestricted() {
        // Arrange
        User owner = mock(User.class);
        User viewer = mock(User.class);
        UserId viewerId = new UserId(UUID.randomUUID());
        ProfileVisibilitySettings settings = mock(ProfileVisibilitySettings.class);

        when(owner.getProfileVisibilitySettings()).thenReturn(settings);
        when(settings.canSeeStatisticsAsFriends()).thenReturn(false);

        when(findByIdOptionalUserService.findByIdOptional(new UserId(userId))).thenReturn(Optional.of(owner));
        when(findByIdOptionalUserService.findByIdOptional(viewerId)).thenReturn(Optional.of(viewer));

        // Act
        ProfileStatisticDto result = gameSessionService.getProfileStatistic(new UserId(userId), viewerId);

        // Assert
        assertEquals(0.0, result.totalPlaytime());
        assertNull(result.mostPlayedGameId());
        assertEquals(0.0, result.completion());
        assertEquals(0, result.totalGames());

        verifyNoInteractions(gameSessionRepository);
    }

    @Test
    void getProfileStatistic_ShouldReturnFullStats_WhenUserIsOwner() {
        // Arrange
        User owner = mock(User.class);

        when(findByIdOptionalUserService.findByIdOptional(new UserId(userId))).thenReturn(Optional.of(owner));
        List<GameId> ownedGames = List.of(new GameId(UUID.randomUUID()));
        when(facadeUserService.getOwnedGamesForUser(new UserId(userId))).thenReturn(ownedGames);
        when(gameSessionRepository.findByParticipantId(new UserId(userId))).thenReturn(List.of());

        // Act
        ProfileStatisticDto result = gameSessionService.getProfileStatistic(new UserId(userId), new UserId(userId));

        // Assert
        assertNotNull(result);
        assertEquals(ownedGames.size(), result.totalGames());
        verify(gameSessionRepository).findByParticipantId(new UserId(userId));
    }
}