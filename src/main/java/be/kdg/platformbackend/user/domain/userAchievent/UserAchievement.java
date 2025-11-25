package be.kdg.platformbackend.user.domain.userAchievent;

import be.kdg.platformbackend.shop.domain.identifiers.AchievementId;
import lombok.Getter;
import lombok.Setter;
import org.jmolecules.ddd.annotation.Entity;

@Getter
@Entity
public class UserAchievement {
    private final AchievementId achievementId;

    @Setter
    private int currentProgress;
    private final int maxProgress; //omdat we niet willen koppelen met achievements doen we het zo

    public UserAchievement(int currentProgress, int maxProgress, AchievementId achievementId) {
        this.currentProgress = currentProgress;
        this.maxProgress = maxProgress;
        this.achievementId = achievementId;
    }

    public void updateProgress(int progress) {
        if (progress > maxProgress) {
            throw new IllegalArgumentException("Progress exceeds max progress");
        }
        this.currentProgress = progress;
    }
}
