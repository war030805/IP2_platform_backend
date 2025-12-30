package be.kdg.platformbackend.user.domain;

import lombok.Getter;
import org.jmolecules.ddd.annotation.Entity;
import org.springframework.data.annotation.Id;

@Entity
@Getter
public class ProfileVisibilitySettings {
    @Id
    private final UserId userId;
    private ProfileVisibility statistics;
    private ProfileVisibility achievements;
    private ProfileVisibility progress;

    public ProfileVisibilitySettings(UserId userId) {
        this.userId = userId;
        this.statistics = ProfileVisibility.PUBLIC;
        this.achievements = ProfileVisibility.PUBLIC;
        this.progress = ProfileVisibility.PUBLIC;
    }

    public ProfileVisibilitySettings(UserId userId, ProfileVisibility statistics, ProfileVisibility achievements, ProfileVisibility progression) {
        this.userId = userId;
        this.statistics = statistics;
        this.achievements = achievements;
        this.progress = progression;
    }

    public static ProfileVisibilitySettings defaultSettings(UserId userId) {
        return new ProfileVisibilitySettings(
                userId,
                ProfileVisibility.PUBLIC,
                ProfileVisibility.PUBLIC,
                ProfileVisibility.PUBLIC
        );
    }

    public void updateSettings(ProfileVisibility statistics, ProfileVisibility achievements, ProfileVisibility progress) {
        this.statistics = statistics;
        this.achievements = achievements;
        this.progress = progress;
    }

    public boolean canSeeAchievementsAsFriends() {
        return canSeeAsFriends(achievements);
    }

    public boolean canSeeStatisticsAsFriends() {
        return canSeeAsFriends(statistics);
    }

    public boolean canSeeAsFriends(ProfileVisibility profileVisibility) {
        return profileVisibility.equals(ProfileVisibility.PUBLIC) || profileVisibility.equals(ProfileVisibility.FRIENDS_ONLY);
    }

    public boolean canSeeProgressAsFriends() {
        return canSeeAsFriends(progress);
    }

    public boolean canSeeAchievementsAsNotFriends() {
        return canSeeAsNotFriends(achievements);
    }

    public boolean canSeeAsNotFriends(ProfileVisibility profileVisibility) {
        return profileVisibility.equals(ProfileVisibility.PUBLIC);
    }

    public boolean canSeeStatisticsAsNotFriends() {
        return canSeeAsNotFriends(statistics);
    }

    public boolean canSeeProgressAsNotFriends() {
        return canSeeAsNotFriends(progress);
    }
}
