package be.kdg.platformbackend.shop.domain.game;

import be.kdg.platformbackend.shop.domain.identifiers.AchievementId;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import lombok.Getter;
import org.jmolecules.ddd.annotation.Entity;
import org.jmolecules.ddd.annotation.Identity;

@Entity
@Getter
public class Achievement {
    @Identity
    private final AchievementId id;

    private final GameId gameId;

    private final String name;

    private final String description;

    private final int maxProgress;

    private final int points;

    private final AchievementType achievementType;

    public Achievement(AchievementId id, GameId gameId, String name, String description, int maxProgress, int points, AchievementType achievementType) {
        this.id = id;
        this.gameId = gameId;
        this.name = name;
        this.description = description;
        this.maxProgress = maxProgress;
        this.points = points;
        this.achievementType = achievementType;
    }
}