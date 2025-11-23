package be.kdg.platformbackend.achievement.infrastructure.userAchievement.jpa;

import jakarta.persistence.*;

@Entity
@Table(name = "user_achievements")
public class JpaUserAchievementEntity {

    @EmbeddedId
    private JpaUserAchievementId id;

    @Column(nullable = false)
    private int currentProgress;

    @Column(nullable = false)
    private int maxProgress; // omdat we niet willen koppelen met achievements doen we het zo


    protected JpaUserAchievementEntity() {
    } // for JPA


}
