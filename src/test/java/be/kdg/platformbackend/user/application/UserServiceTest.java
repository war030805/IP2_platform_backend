package be.kdg.platformbackend.user.application;

import be.kdg.platformbackend.shared.domain.NotFoundException;
import be.kdg.platformbackend.shop.domain.identifiers.AchievementId;
import be.kdg.platformbackend.user.domain.User;
import be.kdg.platformbackend.user.domain.UserId;
import be.kdg.platformbackend.user.domain.UserRepository;
import be.kdg.platformbackend.user.domain.userAchievent.UserAchievement;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {
    @InjectMocks
    private UserService sut;

    @Mock
    private UserRepository userRepository;


    @Test
    public void shouldUpDateProgressWhenCurrentProgressIsValid() {
        // Arrange
        AchievementId achievementId = AchievementId.random();
        int maxProgress = 100;
        int currentProgress = 0;
        var userAchievement= new UserAchievement(currentProgress, maxProgress, achievementId);
        UserId userId= UserId.random();

        var username="username";
        var displayName="displayName";
        var email="email";
        var bio="bio";

        var user=new User(
                userId,
                username,
                displayName,
                email,
                bio,
                List.of(userAchievement)
        );

        given(userRepository.findById(userId.id())).willReturn(Optional.of(user));

        int changeProgress = 10;
        // Act
        sut.updateAchievementProgress(userId, achievementId, changeProgress);

        // Assert
        var assertUserAchievement= new UserAchievement(changeProgress, maxProgress, achievementId);

        var assertUser= new User(
                userId,
                username,
                displayName,
                email,
                bio,
                List.of(assertUserAchievement)
        );

        assertThat(user)
                .usingRecursiveComparison()
                .isEqualTo(assertUser);
    }

    @Test
    public void shouldNotUpDateProgressWhenUserNotExists() {
        // Arrange
        AchievementId achievementId = AchievementId.random();
        UserId userId= UserId.random();

        given(userRepository.findById(userId.id())).willReturn(Optional.empty());

        int changeProgress = 10;

        // Act & Assert
        assertThrows(NotFoundException.class, () -> sut.updateAchievementProgress(userId, achievementId, changeProgress));

    }

    @Test
    public void shouldNotUpDateProgressWhenUserAchievementNotExists() {
        // Arrange
        AchievementId achievementId = AchievementId.random();
        UserId userId= UserId.random();

        var username="username";
        var displayName="displayName";
        var email="email";
        var bio="bio";

        var user=new User(
                userId,
                username,
                displayName,
                email,
                bio,
                List.of()
        );

        given(userRepository.findById(userId.id())).willReturn(Optional.of(user));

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
        var userAchievement= new UserAchievement(currentProgress, maxProgress, achievementId);
        UserId userId= UserId.random();

        var username="username";
        var displayName="displayName";
        var email="email";
        var bio="bio";

        var user=new User(
                userId,
                username,
                displayName,
                email,
                bio,
                List.of(userAchievement)
        );

        given(userRepository.findById(userId.id())).willReturn(Optional.of(user));

        int changeProgress = 10000;
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> sut.updateAchievementProgress(userId, achievementId, changeProgress));
    }
}