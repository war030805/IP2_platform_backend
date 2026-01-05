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
    private  LocalDateTime unlockedAt;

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

    public void markAsAcquired(int maxProgress, LocalDateTime unlockedAt) {
        if (currentProgress < maxProgress) {
            currentProgress = maxProgress;
        }

        if(this.unlockedAt == null) this.unlockedAt = unlockedAt;
    }
}
