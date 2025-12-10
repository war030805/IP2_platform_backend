package be.kdg.platformbackend.user.application;

import be.kdg.platformbackend.library.domain.OwnedGame;
import be.kdg.platformbackend.shared.domain.DuplicateValuesException;
import be.kdg.platformbackend.shared.domain.NotFoundException;
import be.kdg.platformbackend.shop.domain.identifiers.AchievementId;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.user.domain.ProfileVisibilitySettings;
import be.kdg.platformbackend.user.domain.User;
import be.kdg.platformbackend.user.domain.UserId;
import be.kdg.platformbackend.user.domain.UserRepository;
import be.kdg.platformbackend.user.domain.status.UserStatus;
import be.kdg.platformbackend.user.domain.userAchievent.UserAchievement;
import be.kdg.platformbackend.user.domain.userAchievent.UserAchievementRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {
    private UserService sut;

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserAchievementRepository userAchievementRepository;

    @BeforeEach
    void setUp() {
        sut = new UserService(userRepository, userAchievementRepository);
    }

    @Test
    public void shouldUpDateProgressWhenCurrentProgressIsValid() {
        // Arrange
        AchievementId achievementId = AchievementId.random();
        int maxProgress = 100;
        int currentProgress = 0;
        var userAchievement = new UserAchievement(currentProgress, maxProgress, achievementId);
        UserId userId = UserId.random();

        var username = "username";
        var displayName = "displayName";
        var email = "email";
        var bio = "bio";
        var level = 1;

        var status = UserStatus.ONLINE;
        var lastSeen = LocalDateTime.now();

        var user = new User(
                userId,
                username,
                displayName,
                email,
                bio,
                level,
                status,
                lastSeen,
                List.of(userAchievement),
                new ArrayList<>(),
                new HashSet<>(),
                new ProfileVisibilitySettings(userId)
        );

        given(userRepository.findById(userId)).willReturn(Optional.of(user));

        int changeProgress = 10;
        // Act
        sut.updateAchievementProgress(userId, achievementId, changeProgress);

        // Assert
        var assertUserAchievement = new UserAchievement(changeProgress, maxProgress, achievementId);

        var assertUser = new User(
                userId,
                username,
                displayName,
                email,
                bio,
                level,
                status,
                lastSeen,
                List.of(userAchievement),
                new ArrayList<>(),
                new HashSet<>(),
                new ProfileVisibilitySettings(userId)
        );

        assertThat(user)
                .usingRecursiveComparison()
                .isEqualTo(assertUser);
    }

    @Test
    public void shouldNotUpDateProgressWhenUserNotExists() {
        // Arrange
        AchievementId achievementId = AchievementId.random();
        UserId userId = UserId.random();

        given(userRepository.findById(userId)).willReturn(Optional.empty());

        int changeProgress = 10;

        // Act & Assert
        assertThrows(NotFoundException.class, () -> sut.updateAchievementProgress(userId, achievementId, changeProgress));

    }

    @Test
    public void shouldNotUpDateProgressWhenUserAchievementNotExists() {
        // Arrange
        AchievementId achievementId = AchievementId.random();
        UserId userId = UserId.random();

        var username = "username";
        var displayName = "displayName";
        var email = "email";
        var bio = "bio";
        var level = 1;

        var status = UserStatus.ONLINE;
        var lastSeen = LocalDateTime.now();

        var user = new User(
                userId,
                username,
                displayName,
                email,
                bio,
                level,
                status,
                lastSeen
        );

        given(userRepository.findById(userId)).willReturn(Optional.of(user));

        int changeProgress = 10;
        // Act & Assert
        assertThrows(NotFoundException.class, () -> sut.updateAchievementProgress(userId, achievementId, changeProgress));
    }

    @Test
    public void shouldNotUpDateProgressWhenCurrentProgressIsNotValid() {
        // Arrange
        AchievementId achievementId = AchievementId.random();
        int maxProgress = 100;
        int currentProgress = 0;
        var userAchievement = new UserAchievement(currentProgress, maxProgress, achievementId);
        UserId userId = UserId.random();

        var username = "username";
        var displayName = "displayName";
        var email = "email";
        var bio = "bio";
        var level = 1;

        var status = UserStatus.ONLINE;
        var lastSeen = LocalDateTime.now();

        var user = new User(
                userId,
                username,
                displayName,
                email,
                bio,
                level,
                status,
                lastSeen,
                List.of(userAchievement),
                new ArrayList<>(),
                new HashSet<>(),
                new ProfileVisibilitySettings(userId)
        );

        given(userRepository.findById(userId)).willReturn(Optional.of(user));

        int changeProgress = 10000;
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> sut.updateAchievementProgress(userId, achievementId, changeProgress));
    }


    @Test
    void shouldUpdateOwnedGameHoursWhenExists() {
        // Arrange
        var userId = UserId.random();
        var gameId = GameId.random();


        OwnedGame ownedGame = new OwnedGame(gameId, 10);
        var user = new User(userId, "test", "test", "email", "bio", 1, UserStatus.ONLINE, LocalDateTime.now(),
                new ArrayList<>(),
                List.of(ownedGame),
                new HashSet<>(),
                new ProfileVisibilitySettings(userId)
        );
        int newHours = 50;

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        // Act
        sut.updateOwnedGame(userId, gameId, newHours);

        // Assert
        assertEquals(newHours, ownedGame.getHoursPlayed());
        verify(userRepository, times(1)).save(user);
    }

    @Test
    void shouldThrowNotFoundExceptionWhenUpdatingNonExistingOwnedGame() {
        // Arrange
        var userId = UserId.random();
        var gameId = GameId.random();
        int newHours = 50;

        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(NotFoundException.class, () -> sut.updateOwnedGame(userId, gameId, newHours));
        verify(userRepository, times(1)).findById(userId);
    }

    //add userFavorite
    @Test
    void addUserFavorite_ShouldAddFavorite_WhenNotDuplicate() {
        // Arrange
        UserId userId = UserId.random();
        GameId gameId = GameId.random();

        var user = new User(userId, "test", "test", "email", "bio", 1, UserStatus.ONLINE, LocalDateTime.now());

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        // Act
        sut.addFavoriteGame(userId, gameId);

        // Assert
        verify(userRepository).save(user);
    }

    @Test
    void addUserFavorite_ShouldThrowDuplicate_WhenAlreadyFavorited() {
        // Arrange
        UserId userId = UserId.random();
        GameId gameId = GameId.random();

        var favorites = new HashSet<GameId>();
        favorites.add(gameId);

        var user = new User(
                userId, "test", "test", "email", "bio", 1, UserStatus.ONLINE,
                LocalDateTime.now(),
                new ArrayList<>(),
                new ArrayList<>(),
                favorites,
                new ProfileVisibilitySettings(userId)
        );

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        // Act & Assert
        assertThrows(DuplicateValuesException.class,
                () -> sut.addFavoriteGame(userId, gameId)
        );
    }

    //unfavorite a game
    @Test
    void unFavoriteGame_ShouldRemoveFavorite_WhenUserMatches() {
        // Arrange
        UserId userId = UserId.random();
        GameId gameId = GameId.random();

        var favorites = new HashSet<GameId>();
        favorites.add(gameId);

        var user = new User(
                userId, "test", "test", "email", "bio", 1, UserStatus.ONLINE,
                LocalDateTime.now(),
                new ArrayList<>(),
                new ArrayList<>(),
                favorites,
                new ProfileVisibilitySettings(userId)
        );

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        // Act
        sut.unFavoriteGame(userId, gameId);

        // Assert
        verify(userRepository).save(user);
    }


    @Test
    void unFavoriteGame_ShouldThrowNotFound_WhenFavoriteNotFound() {
        // Arrange
        UserId userId = UserId.random();
        GameId gameId = GameId.random();

        var user = new User(userId, "test", "test", "email", "bio", 1, UserStatus.ONLINE, LocalDateTime.now());

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        // Act & Assert
        assertThrows(NotFoundException.class, () -> sut.unFavoriteGame(userId, gameId));
    }

    @Test
    void unFavoriteGame_ShouldThrowNOtFound_WhenUserDoesNotMatch() {
        // Arrange
        UserId userId = UserId.random();
        GameId gameId = GameId.random();

        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(NotFoundException.class, () -> sut.unFavoriteGame(userId, gameId));
    }
}