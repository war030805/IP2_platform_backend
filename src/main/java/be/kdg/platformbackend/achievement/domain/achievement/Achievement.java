package be.kdg.platformbackend.achievement.domain.achievement;

import org.jmolecules.ddd.annotation.Entity;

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

    public AchievementId getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public int getMaxProgress() {
        return maxProgress;
    }

    public int getPoints() {
        return points;
    }
}
