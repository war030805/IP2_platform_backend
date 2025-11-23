package be.kdg.platformbackend.achievement.domain.userAchievent;

import be.kdg.platformbackend.achievement.domain.achievement.AchievementId;
import org.jmolecules.ddd.annotation.Entity;

@Entity
public class UserAchievement {
    private AchievementId achievementId;

    private int currentProgress;
    private int maxProgress; //omdat we niet willen koppelen met achievements doen we het zo

    public UserAchievement(int currentProgress, int maxProgress, AchievementId achievementId) {
        this.currentProgress = currentProgress;
        this.maxProgress = maxProgress;
        this.achievementId = achievementId;
    }

    public AchievementId getAchievementId() {
        return achievementId;
    }

    public int getCurrentProgress() {
        return currentProgress;
    }

    public int getMaxProgress() {
        return maxProgress;
    }
}
