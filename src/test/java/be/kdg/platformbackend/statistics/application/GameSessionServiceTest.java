package be.kdg.platformbackend.statistics.application;

import be.kdg.platformbackend.shared.api.dto.GameSessionRegisterDto;
import be.kdg.platformbackend.shared.application.FacadeFindByIdOptionalUserService;
import be.kdg.platformbackend.shared.application.FacadeGamesService;
import be.kdg.platformbackend.shop.domain.game.Game;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.statistics.domain.GameSession;
import be.kdg.platformbackend.statistics.domain.GameSessionRepository;
import be.kdg.platformbackend.statistics.domain.GameSessionStatus;
import be.kdg.platformbackend.statistics.domain.SessionId;
import be.kdg.platformbackend.user.domain.User;
import be.kdg.platformbackend.user.domain.UserId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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
        UUID gameId = UUID.randomUUID();
        Game game = mock(Game.class);
        when(game.getName()).thenReturn("Chess");
        when(facadeGamesService.findGameByIdOptional(new GameId(gameId))).thenReturn(Optional.of(game));

        String name = gameSessionService.findGameNameByIdOptional(gameId);

        assertEquals("Chess", name);
        verify(facadeGamesService, times(1)).findGameByIdOptional(new GameId(gameId));
    }


    @Test
    void findGameNameByIdOptional_gameNotFound_throwsException() {
        UUID gameId = UUID.randomUUID();
        when(facadeGamesService.findGameByIdOptional(new GameId(gameId))).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                gameSessionService.findGameNameByIdOptional(gameId));

        assertTrue(ex.getMessage().contains("not found"));
        verify(facadeGamesService, times(1)).findGameByIdOptional(new GameId(gameId));
    }

    @Test
    void getTimePlayedPerGameForUser_returnsTotalHours() {
        UUID gameId = UUID.randomUUID();
        UserId userIdObj = new UserId(userId);

        // User bestaat
        when(findByIdOptionalUserService.findByIdOptional(userIdentifier)).thenReturn(Optional.of(mock(User.class)));

        // Sessions mocken
        GameSession session1 = mock(GameSession.class);
        when(session1.getStartTime()).thenReturn(LocalDateTime.of(2026, 1, 1, 10, 0));
        when(session1.getEndTime()).thenReturn(LocalDateTime.of(2026, 1, 1, 11, 0));

        GameSession session2 = mock(GameSession.class);
        when(session2.getStartTime()).thenReturn(LocalDateTime.of(2026, 1, 1, 12, 0));
        when(session2.getEndTime()).thenReturn(LocalDateTime.of(2026, 1, 1, 13, 30));

        when(gameSessionRepository.findByGameIdAndParticipantId(new GameId(gameId), userIdentifier))
                .thenReturn(List.of(session1, session2));

        double hours = gameSessionService.getTimePlayedPerGameForUser(userIdentifier, gameId);

        // session1 = 1h, session2 = 1.5h => totaal 2.5h
        assertEquals(2.5, hours, 0.001);
    }

    @Test
    void getTimePlayedPerGameForUser_userNotFound_throwsException() {
        UUID gameId = UUID.randomUUID();
        UserId unknownUser = new UserId(UUID.randomUUID());

        when(findByIdOptionalUserService.findByIdOptional(unknownUser)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                gameSessionService.getTimePlayedPerGameForUser(unknownUser, gameId));

        assertTrue(ex.getMessage().contains("not found"));
    }
}