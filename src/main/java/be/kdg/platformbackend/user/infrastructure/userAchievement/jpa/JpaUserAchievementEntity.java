package be.kdg.platformbackend.user.infrastructure.userAchievement.jpa;

import be.kdg.platformbackend.shop.domain.identifiers.AchievementId;
import be.kdg.platformbackend.user.domain.User;
import be.kdg.platformbackend.user.domain.userAchievent.UserAchievement;
import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;

import java.time.LocalDateTime;

@Entity
@Table(name = "user_achievements")
public class JpaUserAchievementEntity {

    @EmbeddedId
    @Getter
    private JpaUserAchievementId id;

    @Column(nullable = false)
    private int currentProgress;

    private LocalDateTime unlockedAt;

    protected JpaUserAchievementEntity() {
    } // for JPA

    public JpaUserAchievementEntity(JpaUserAchievementId id, int currentProgress, LocalDateTime unlockedAt) {
        this.id = id;
        this.currentProgress = currentProgress;
        this.unlockedAt = unlockedAt;
    }

    public static JpaUserAchievementEntity fromDomain(UserAchievement userAchievement, User user) {
        return new JpaUserAchievementEntity(
                new JpaUserAchievementId(user.getId(),userAchievement.getAchievementId()),
                userAchievement.getCurrentProgress(),
                userAchievement.getUnlockedAt()
        );
    }


    public UserAchievement toDomain() {
        return new UserAchievement(
                new AchievementId(id.getAchievementId()),
                currentProgress,
                unlockedAt
        );
    }

    public void updateFromDomain(UserAchievement domain) {
        this.currentProgress = domain.getCurrentProgress();
        this.unlockedAt = domain.getUnlockedAt();
    }
}
