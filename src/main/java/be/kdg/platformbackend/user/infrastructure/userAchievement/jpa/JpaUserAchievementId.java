package be.kdg.platformbackend.user.infrastructure.userAchievement.jpa;

import be.kdg.platformbackend.shop.domain.identifiers.AchievementId;
import be.kdg.platformbackend.user.domain.UserId;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;

import java.io.Serializable;
import java.util.UUID;

@Embeddable
public class JpaUserAchievementId implements Serializable {

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Getter
    @Column(name = "achievement_id", nullable = false)
    private UUID achievementId;

    protected JpaUserAchievementId() {
    } // for JPA

    public JpaUserAchievementId(UserId userId, AchievementId achievementId) {
        this.userId = userId.id();
        this.achievementId = achievementId.id();
    }

}
