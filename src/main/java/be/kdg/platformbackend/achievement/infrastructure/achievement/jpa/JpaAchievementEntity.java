package be.kdg.platformbackend.achievement.infrastructure.achievement.jpa;

import be.kdg.platformbackend.achievement.domain.achievement.Achievement;
import be.kdg.platformbackend.achievement.domain.achievement.AchievementId;
import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "achievements")
public class JpaAchievementEntity {

    @Id
    private UUID id;

    private String name;
    private String description;

    private int maxProgress;

    private int points;


    protected JpaAchievementEntity() {
    } // for JPA

    public JpaAchievementEntity(UUID id, String name, String description, int maxProgress, int points) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.maxProgress = maxProgress;
        this.points = points;
    }

    public static JpaAchievementEntity fromDomain(Achievement achievement) {
        return new JpaAchievementEntity(
                achievement.getId().id(),
                achievement.getName(),
                achievement.getDescription(),
                achievement.getMaxProgress(),
                achievement.getPoints()
        );
    }

    public Achievement toDomain() {
        return new Achievement(
                new AchievementId(id),
                name,
                description,
                maxProgress,
                points
        );
    }
}
