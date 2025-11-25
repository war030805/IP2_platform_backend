package be.kdg.platformbackend.achievement.domain.achievement;

import be.kdg.platformbackend.shared.domain.NotFoundException;
import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

import java.util.UUID;

@ValueObject
public record AchievementId(UUID id) {
    public AchievementId {
        Assert.notNull(id, "Id cannot be null");
    }

    public NotFoundException notFound() {
        return new NotFoundException("Achievement [" + id + "] not found");
    }
}