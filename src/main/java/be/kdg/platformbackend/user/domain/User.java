package be.kdg.platformbackend.user.domain;

import be.kdg.platformbackend.shop.domain.game.Achievement;
import be.kdg.platformbackend.shop.domain.identifiers.AchievementId;
import be.kdg.platformbackend.user.domain.userAchievent.UserAchievement;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Getter
public class User {
    private final UserId id;
    private String username;
    private String displayName;
    private String email;
    private String bio;
    // todo: add friends & library attributes

    private final List<UserAchievement> userAchievements;

    public User(UserId id, String username, String displayName, String email, String bio, List<UserAchievement> userAchievements) {
        this.id = id;
        this.username = username;
        this.displayName = displayName;
        this.email = email;
        this.bio = bio;
        this.userAchievements = userAchievements;
    }

    public User(UserId id, String username, String displayName, String email, String bio) {
        this.id = id;
        this.username = username;
        this.displayName = displayName;
        this.email = email;
        this.bio = bio;
        this.userAchievements = new ArrayList<>();
    }

    public void configureUsername(String username) {
        this.username = username;
    }

    public void configureDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public void configureEmail(String email) {
        this.email = email;
    }

    public void configureBio(String bio) {
        this.bio = bio;
    }

    public void addUserAchievement(List<Achievement> achievements) {
        this.userAchievements.addAll(achievements.stream()
                .map(a -> new UserAchievement(0, a.getMaxProgress(), a.getId()))
                .toList()
        );
    }

    public void AchievementProgress(AchievementId achievementId, int progress) {
        var achievement= userAchievements.stream()
                .filter(a -> a.getAchievementId().equals(achievementId))
                .findFirst()
                .orElseThrow(achievementId::notFound);

        achievement.updateProgress(progress);
    }
}
