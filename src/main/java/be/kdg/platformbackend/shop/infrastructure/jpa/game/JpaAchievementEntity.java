package be.kdg.platformbackend.shop.infrastructure.jpa.game;

import be.kdg.platformbackend.shop.domain.Achievement;
import be.kdg.platformbackend.shop.domain.identifiers.AchievementId;
import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "achievements")
public class JpaAchievementEntity {
    @Id
    private UUID id;
    @Column(nullable = false)
    private String name;
    @Column(nullable = false)
    private String description;
    @Column(nullable = false)
    private int maxProgress;
    @Column(nullable = false)
    private int points;

    public JpaAchievementEntity() {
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
