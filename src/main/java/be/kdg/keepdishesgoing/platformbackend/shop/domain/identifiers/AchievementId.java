package be.kdg.keepdishesgoing.platformbackend.shop.domain.identifiers;

import org.springframework.util.Assert;

import java.util.UUID;

public record AchievementId(UUID id) {
    public AchievementId {
        Assert.notNull(id, "AchievementId must not be null");
    }
}
