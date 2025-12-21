package be.kdg.platformbackend.shop.infrastructure.jpa.game;

import be.kdg.platformbackend.shop.domain.game.Achievement;
import be.kdg.platformbackend.shop.domain.game.AchievementType;
import be.kdg.platformbackend.shop.domain.identifiers.AchievementId;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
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
    @Enumerated(EnumType.STRING)
    private AchievementType type;

    @ManyToOne
    @JoinColumn(name = "game_id", nullable = false)
    private JpaGameEntity game;

    public JpaAchievementEntity() {
    }

    public JpaAchievementEntity(UUID id, String name, String description, int maxProgress, int points, AchievementType type , JpaGameEntity game) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.maxProgress = maxProgress;
        this.points = points;
        this.type = type;
        this.game = game;
    }

    public Achievement toDomain() {
        return new Achievement(
                new AchievementId(id),
                new GameId(game.getId()),
                name,
                description,
                maxProgress,
                points,
                type
        );
    }


    public static JpaAchievementEntity fromDomain(Achievement achievement) {
        return new JpaAchievementEntity(
                achievement.getId().id(),
                achievement.getName(),
                achievement.getDescription(),
                achievement.getMaxProgress(),
                achievement.getPoints(),
                achievement.getAchievementType(),
                null // Game will be set in the JpaGameEntity when adding achievements
        );
    }

    public void setGame(JpaGameEntity game) {
        this.game = game;
    }
}
