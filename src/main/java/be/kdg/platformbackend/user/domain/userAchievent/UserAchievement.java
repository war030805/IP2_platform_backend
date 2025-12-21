package be.kdg.platformbackend.user.domain.userAchievent;

import be.kdg.platformbackend.shop.domain.identifiers.AchievementId;
import lombok.Getter;
import org.jmolecules.ddd.annotation.Entity;

import java.time.LocalDateTime;

@Getter
@Entity
public class UserAchievement {
    private final AchievementId achievementId;
    private int currentProgress;
    private final LocalDateTime unlockedAt;

    public UserAchievement(AchievementId achievementId) {
        this.achievementId = achievementId;
        this.currentProgress = 0;
        this.unlockedAt = null;
    }

    public UserAchievement(AchievementId achievementId, int currentProgress, LocalDateTime unlockedAt) {
        this.achievementId = achievementId;
        this.currentProgress = currentProgress;
        this.unlockedAt = unlockedAt;
    }

    public void addProgress(int amount, int maxProgress) {
        currentProgress = Math.min(currentProgress + amount, maxProgress);
    }

    public boolean isUnlocked() {
        return unlockedAt != null;
    }

    public void markAsAcquired(int maxProgress) {
        if (currentProgress < maxProgress) {
            currentProgress = maxProgress;
        }
    }
}
