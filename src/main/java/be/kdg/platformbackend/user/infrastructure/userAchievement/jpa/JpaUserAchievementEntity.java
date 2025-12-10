package be.kdg.platformbackend.user.infrastructure.userAchievement.jpa;

import be.kdg.platformbackend.shop.domain.identifiers.AchievementId;
import be.kdg.platformbackend.user.domain.User;
import be.kdg.platformbackend.user.domain.userAchievent.UserAchievement;
import jakarta.persistence.*;
import lombok.Getter;

@Entity
@Table(name = "user_achievements")
public class JpaUserAchievementEntity {

    @EmbeddedId
    @Getter
    private JpaUserAchievementId id;

    @Column(nullable = false)
    private int currentProgress;

    @Column(nullable = false)
    private int maxProgress; // omdat we niet willen koppelen met achievements doen we het zo


    protected JpaUserAchievementEntity() {
    } // for JPA

    public JpaUserAchievementEntity(JpaUserAchievementId id, int maxProgress, int currentProgress) {
        this.id = id;
        this.maxProgress = maxProgress;
        this.currentProgress = currentProgress;
    }

    public static JpaUserAchievementEntity fromDomain(UserAchievement userAchievement, User user) {
        return new JpaUserAchievementEntity(
                new JpaUserAchievementId(user.getId(),userAchievement.getAchievementId()),
                userAchievement.getMaxProgress(),
                userAchievement.getCurrentProgress()
        );
    }


    public UserAchievement toDomain() {
        return new UserAchievement(
                currentProgress,
                maxProgress,
                new AchievementId(id.getAchievementId())
        );
    }

    public void updateFromDomain(UserAchievement domain) {
        this.currentProgress = domain.getCurrentProgress();
        this.maxProgress = domain.getMaxProgress();
    }
}
