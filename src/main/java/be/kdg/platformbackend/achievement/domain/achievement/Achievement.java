package be.kdg.platformbackend.achievement.domain.achievement;

import lombok.Getter;
import org.jmolecules.ddd.annotation.Entity;

@Getter
@Entity
public class Achievement {
    private AchievementId id;

    private String name;
    private String description;

    private int maxProgress;

    private int points;

    public Achievement(AchievementId id, String name, String description, int maxProgress, int points) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.maxProgress = maxProgress;
        this.points = points;
    }

}
