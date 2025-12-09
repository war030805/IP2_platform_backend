package be.kdg.platformbackend.library;

import be.kdg.platformbackend.library.application.OwnedGameService;
import be.kdg.platformbackend.library.domain.OwnedGame;
import be.kdg.platformbackend.library.domain.OwnedGameRepository;
import be.kdg.platformbackend.shared.domain.NotFoundException;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.user.domain.UserId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OwnedGameServiceUnitTests {

    @Mock
    private OwnedGameRepository ownedGameRepository;

    private OwnedGameService sut;

    @BeforeEach
    void setUp() {
        sut= new OwnedGameService(ownedGameRepository);
    }


    @Test
    void shouldReturnOwnedGameWhenExists() {
        // Arrange
        UUID userId = UUID.randomUUID();
        UUID gameId = UUID.randomUUID();
        OwnedGame ownedGame = mock(OwnedGame.class);

        when(ownedGameRepository.findByGameIdAndUserId(userId, gameId)).thenReturn(Optional.of(ownedGame));

        // Act
        OwnedGame result = sut.getOwnedGameByUserIdAndGameId(new UserId(userId), new GameId(gameId));

        // Assert
        assertThat(result).isEqualTo(ownedGame);
        verify(ownedGameRepository, times(1)).findByGameIdAndUserId(userId, gameId);
    }

    @Test
    void shouldThrowNotFoundExceptionWhenOwnedGameNotExists() {
        // Arrange
        UUID userId = UUID.randomUUID();
        UUID gameId = UUID.randomUUID();

        when(ownedGameRepository.findByGameIdAndUserId(userId, gameId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(NotFoundException.class,
                () -> sut.getOwnedGameByUserIdAndGameId(new UserId(userId), new GameId(gameId)));
        verify(ownedGameRepository, times(1)).findByGameIdAndUserId(userId, gameId);
    }


    @Test
    void shouldReturnOwnedGamesByUserIdWhenExists() {
        // Arrange
        UUID userId = UUID.randomUUID();
        OwnedGame ownedGame1 = mock(OwnedGame.class);
        OwnedGame ownedGame2 = mock(OwnedGame.class);

        when(ownedGameRepository.findByUserId(userId)).thenReturn(Optional.of(List.of(ownedGame1, ownedGame2)));

        // Act
        List<OwnedGame> result = sut.getOwnedGamesByUserId(new UserId(userId));

        // Assert
        assertThat(result).containsExactly(ownedGame1, ownedGame2);
        verify(ownedGameRepository, times(1)).findByUserId(userId);
    }

    @Test
    void shouldThrowNotFoundExceptionWhenUserHasNoOwnedGames() {
        // Arrange
        UUID userId = UUID.randomUUID();

        when(ownedGameRepository.findByUserId(userId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(NotFoundException.class, () -> sut.getOwnedGamesByUserId(new UserId(userId)));
        verify(ownedGameRepository, times(1)).findByUserId(userId);
    }
}
