package be.kdg.platformbackend.shop.domain.identifiers;

import be.kdg.platformbackend.shared.domain.NotFoundException;
import be.kdg.platformbackend.shared.domain.NotFoundThrower;
import org.springframework.util.Assert;

import java.util.UUID;

public record AchievementId(UUID id) implements NotFoundThrower {
    public AchievementId {
        Assert.notNull(id, "AchievementId must not be null");
    }

    public static AchievementId random() {
        return new AchievementId(UUID.randomUUID());
    }

    @Override
    public String notFoundMessage() {
        return "Achievement with id ["+ id +" ] not found";
    }
}
