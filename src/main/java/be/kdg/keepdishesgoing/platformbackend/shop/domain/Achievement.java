package be.kdg.keepdishesgoing.platformbackend.shop.domain;

import be.kdg.keepdishesgoing.platformbackend.shop.domain.identifiers.AchievementId;
import be.kdg.keepdishesgoing.platformbackend.shop.domain.identifiers.GameId;
import lombok.Getter;
import org.jmolecules.ddd.annotation.Entity;
import org.jmolecules.ddd.annotation.Identity;

@Entity
public class Achievement {
    @Identity
    @Getter
    private final AchievementId id;

    @Getter
    private GameId gameId;

    @Getter
    private String name;

    @Getter
    private String description;

    @Getter
    private int maxProgress;

    @Getter
    private int points;

    public Achievement(AchievementId id, GameId gameId, String name, String description, int maxProgress, int points) {
        this.id = id;
        this.gameId = gameId;
        this.name = name;
        this.description = description;
        this.maxProgress = maxProgress;
        this.points = points;
    }
}
