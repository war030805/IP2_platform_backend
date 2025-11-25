package be.kdg.platformbackend.user.domain;

import be.kdg.platformbackend.achievement.domain.achievement.AchievementId;
import be.kdg.platformbackend.achievement.domain.userAchievent.UserAchievement;
import be.kdg.platformbackend.game.domain.Game;
import be.kdg.platformbackend.library.domain.UserLibrary;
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
    // todo: add friends & library attribute

    private final List<UserLibrary> userLibraries;
    private final List<UserAchievement>  userAchievements;

    public User(UserId id, String username, String displayName, String email, String bio,
                List<UserLibrary> userLibraries,  List<UserAchievement> userAchievement) {
        this.id = id;
        this.username = username;
        this.displayName = displayName;
        this.email = email;
        this.bio = bio;
        this.userLibraries = new ArrayList<>(userLibraries);
        this.userAchievements = new ArrayList<>(userAchievement);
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

    public void buyGame(Game game) {
        userLibraries.add(new UserLibrary(game.getId()));

        game.getAchievements()
                .forEach(achievement -> userAchievements.add(
                        new UserAchievement(
                                0,
                                achievement.getMaxProgress(),
                                achievement.getId())
                ));
    }

    public void updateProgress(AchievementId achievementId, int progress) {
        var userAchievement=userAchievements.stream()
                .filter(a -> a.getAchievementId().equals(achievementId))
                .findFirst()
                .orElseThrow(achievementId::notFound);

        userAchievement.updateProgress(progress);
    }
}
