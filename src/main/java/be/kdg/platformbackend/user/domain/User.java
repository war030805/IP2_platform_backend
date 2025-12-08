package be.kdg.platformbackend.user.domain;

import be.kdg.platformbackend.shop.domain.game.Achievement;
import be.kdg.platformbackend.shop.domain.identifiers.AchievementId;
import be.kdg.platformbackend.user.domain.status.UserStatus;
import be.kdg.platformbackend.user.domain.userAchievent.UserAchievement;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
public class User {
    private final UserId id;
    private String username;
    private String displayName;
    private String email;
    private String bio;
    private double level;
    private UserStatus status;
    private LocalDateTime lastSeen;
    private final List<UserAchievement> userAchievements;

    public User(UserId id, String username, String displayName, String email, String bio, double level, List<UserAchievement> userAchievements) {
        this.id = id;
        this.username = username;
        this.displayName = displayName;
        this.email = email;
        this.bio = bio;
        this.level = level;
        this.userAchievements = userAchievements;
        this.status = UserStatus.OFFLINE;
        this.lastSeen = LocalDateTime.of(1970, 1, 1, 0, 0);;
    }

    public User(UserId id, String username, String displayName, String email, String bio, double level, UserStatus status, LocalDateTime lastSeen, List<UserAchievement> userAchievements) {
        this.id = id;
        this.username = username;
        this.displayName = displayName;
        this.email = email;
        this.bio = bio;
        this.level = level;
        this.status = status;
        this.lastSeen = lastSeen;
        this.userAchievements = userAchievements;
    }

    public User(UserId id, String username, String displayName, String email, String bio, double level) {
        this.id = id;
        this.username = username;
        this.displayName = displayName;
        this.email = email;
        this.bio = bio;
        this.level = level;
        this.userAchievements = new ArrayList<>();
        this.status = UserStatus.OFFLINE;
        this.lastSeen = LocalDateTime.of(1970, 1, 1, 0, 0);;
    }

    public User(UserId id, String username, String displayName, String email, String bio, double level, UserStatus userStatus, LocalDateTime localDateTime) {
        this.id = id;
        this.username = username;
        this.displayName = displayName;
        this.email = email;
        this.bio = bio;
        this.level = level;
        this.userAchievements = new ArrayList<>();
        this.status = userStatus;
        this.lastSeen = localDateTime;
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

    private void setOnline(){this.status = UserStatus.ONLINE;}
    public void setOffline(){this.status = UserStatus.OFFLINE;}

    public void heartbeat() {
        setOnline();
        this.lastSeen = LocalDateTime.now();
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
