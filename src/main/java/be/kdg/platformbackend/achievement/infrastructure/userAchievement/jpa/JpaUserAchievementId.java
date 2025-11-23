package be.kdg.platformbackend.achievement.infrastructure.userAchievement.jpa;

import be.kdg.platformbackend.achievement.domain.achievement.AchievementId;
import be.kdg.platformbackend.user.domain.UserId;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.UUID;

@Embeddable
public class JpaUserAchievementId implements Serializable {

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "achievement_id", nullable = false)
    private UUID achievementId;

    protected JpaUserAchievementId() {
    } // for JPA

    public JpaUserAchievementId(UserId userId, AchievementId achievementId) {
        this.userId = userId.id();
        this.achievementId = achievementId.id();
    }

    public UUID getAchievementId() {
        return achievementId;
    }
}
