package be.kdg.platformbackend.user.application;

import be.kdg.platformbackend.friends.application.FriendshipService;
import be.kdg.platformbackend.friends.domain.FriendRequestRepository;
import be.kdg.platformbackend.friends.domain.FriendshipRepository;
import be.kdg.platformbackend.library.domain.OwnedGame;
import be.kdg.platformbackend.notification.domain.Notification;
import be.kdg.platformbackend.notification.domain.NotificationId;
import be.kdg.platformbackend.notification.domain.NotificationType;
import be.kdg.platformbackend.shared.application.FacadeFriendRequestAnalyticsService;
import be.kdg.platformbackend.shared.application.FacadeGamesService;
import be.kdg.platformbackend.shared.application.NotificationService;
import be.kdg.platformbackend.notification.application.NotificationService;
import be.kdg.platformbackend.shared.domain.DuplicateValuesException;
import be.kdg.platformbackend.shared.domain.NotFoundException;
import be.kdg.platformbackend.shop.domain.game.Achievement;
import be.kdg.platformbackend.shop.domain.game.AchievementType;
import be.kdg.platformbackend.shop.domain.identifiers.AchievementId;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.user.domain.*;
import be.kdg.platformbackend.user.domain.status.UserStatus;
import be.kdg.platformbackend.user.domain.userAchievent.UserAchievement;
import be.kdg.platformbackend.user.domain.userAchievent.UserAchievementRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {
    private UserService sut;

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserAchievementRepository userAchievementRepository;

    @Mock
    private FriendshipRepository friendshipRepository;

    @Mock
    private FacadeFriendRequestAnalyticsService facadeFriendRequestAnalyticsService;

    @Mock
    private FriendRequestRepository friendRequestRepository;

    @Mock
    private NotificationService notificationService;

    @Mock
    private FacadeGamesService gamesService;

    @BeforeEach
    void setUp() {
        var findByIdOptionalUserService= new FindByIdOptionalUserService(
                userRepository
        );
        var friendService= new FriendshipService(
                friendshipRepository,
                friendRequestRepository,
                findByIdOptionalUserService,
                notificationService,
                facadeFriendRequestAnalyticsService
        );
        sut = new UserService(
                userRepository,
                friendService,
                gamesService
        );
    }

    @Test
    void shouldCreateUserAchievementAndUpdateProgress() {
        // Arrange
        UserId userId = UserId.random();
        Achievement achievement = achievement(100);
        User user = baseUser(userId);

        // Act
        user.addAchievementProgress(achievement, 10);

        // Assert
        UserAchievement ua = user.getUserAchievements().getFirst();
        assertThat(ua.getAchievementId()).isEqualTo(achievement.getId());
        assertThat(ua.getCurrentProgress()).isEqualTo(10);
        assertThat(ua.getUnlockedAt()).isNull();
    }

    @Test
    void shouldUpdateOwnedGameHoursWhenExists() {
        // Arrange
        var userId = UserId.random();
        var gameId = GameId.random();


        OwnedGame ownedGame = new OwnedGame(gameId, 10, LocalDateTime.now());
        var user = new User(userId, "test", "test", "email", "bio", 1,10,  UserStatus.ONLINE, LocalDateTime.now(),
                new ArrayList<>(),
                List.of(ownedGame),
                new HashSet<>(),
                new ProfileVisibilitySettings(userId),
                NotificationPreference.NONE,
                List.of()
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

        var user = new User(userId, "test", "test", "email", "bio", 1, 10, UserStatus.ONLINE, LocalDateTime.now(), NotificationPreference.NONE);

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
                userId, "test", "test", "email", "bio", 1, 10, UserStatus.ONLINE,
                LocalDateTime.now(),
                new ArrayList<>(),
                new ArrayList<>(),
                favorites,
                new ProfileVisibilitySettings(userId), NotificationPreference.NONE,
                List.of()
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
                userId, "test", "test", "email", "bio", 1, 10, UserStatus.ONLINE,
                LocalDateTime.now(),
                new ArrayList<>(),
                new ArrayList<>(),
                favorites,
                new ProfileVisibilitySettings(userId), NotificationPreference.NONE,
                List.of()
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

        var user = new User(userId, "test", "test", "email", "bio", 1, 10, UserStatus.ONLINE, LocalDateTime.now(), NotificationPreference.NONE);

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

    @Test
    void readAllNotificationsFromUser_ShouldMarkAllAsRead_WhenUserExists() {
        // Arrange
        UserId userId = UserId.random();
        Notification notification1 = new Notification(new NotificationId(UUID.randomUUID()), "Test 1", LocalDateTime.now(), NotificationType.SYSTEM, false);
        Notification notification2 = new Notification(new NotificationId(UUID.randomUUID()), "Test 2", LocalDateTime.now(),NotificationType.GAME, true);


        var user = new User(userId, "test", "display", "email", "bio", 1, 10, UserStatus.ONLINE,
                LocalDateTime.now(), List.of(), List.of(), new HashSet<>(),
                new ProfileVisibilitySettings(userId), NotificationPreference.NONE,
                List.of(notification1, notification2));

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        // Act
        sut.readAllNotificationsfromUser(userId);

        // Assert
        assertTrue(user.getNotifications().stream().allMatch(Notification::isRead));
        verify(userRepository, times(1)).save(user);
    }

    @Test
    void readAllNotificationsFromUser_ShouldThrowException_WhenUserNotFound() {
        // Arrange
        UserId userId = UserId.random();
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> sut.readAllNotificationsfromUser(userId));
        verify(userRepository, never()).save(any());
    }

    @Test
    void deleteAllNotifications_ShouldClearAllNotifications_WhenUserExists() {
        // Arrange
        UserId userId = UserId.random();
        Notification notification1 = new Notification(new NotificationId(UUID.randomUUID()), "Test 1", LocalDateTime.now(), NotificationType.SYSTEM, false);
        Notification notification2 = new Notification(new NotificationId(UUID.randomUUID()), "Test 2", LocalDateTime.now(),NotificationType.GAME, true);

        var user = new User(userId, "test", "display", "email", "bio", 1, 10, UserStatus.ONLINE,
                LocalDateTime.now(), List.of(), List.of(), new HashSet<>(),
                new ProfileVisibilitySettings(userId), NotificationPreference.NONE,
                List.of(notification1, notification2));

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        // Act
        sut.deleteAllNotifications(userId);

        // Assert
        assertTrue(user.getNotifications().isEmpty());
        verify(userRepository, times(1)).save(user);
    }

    @Test
    void deleteAllNotifications_ShouldThrowException_WhenUserNotFound() {
        // Arrange
        UserId userId = UserId.random();
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> sut.deleteAllNotifications(userId));
        verify(userRepository, never()).save(any());
    }


    private User baseUser(UserId userId) {
        return new User(
                userId,
                "username",
                "display",
                "email",
                "bio",
                1,
                10,
                UserStatus.ONLINE,
                LocalDateTime.now(), NotificationPreference.NONE
        );
    }

    private Achievement achievement(int maxProgress) {
        return new Achievement(
                AchievementId.random(),
                GameId.random(),
                "Test achievement",
                "Description",
                maxProgress,
                10,
                AchievementType.WIN
        );
    }
}