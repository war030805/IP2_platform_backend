package be.kdg.platformbackend.achievement.domain.userAchievent;

import be.kdg.platformbackend.achievement.domain.achievement.AchievementId;
import org.jmolecules.ddd.annotation.Entity;

@Entity
public class UserAchievement {
    private AchievementId achievementId;

    private int currentProgress;
    private int maxProgress; //omdat we niet willen koppelen met achievements doen we het zo
}
