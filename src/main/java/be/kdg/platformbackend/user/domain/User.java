package be.kdg.platformbackend.user.domain;

import be.kdg.platformbackend.shop.domain.game.Achievement;
import be.kdg.platformbackend.shop.domain.game.Game;
import be.kdg.platformbackend.user.domain.userAchievent.UserAchievement;
import lombok.Getter;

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

    public void addUserAchievent(List<Achievement> achievements) {
        this.userAchievements.addAll(achievements.stream()
                .map(a -> new UserAchievement(0, a.getMaxProgress(), a.getId()))
                .toList()
        );
    }
}
