package be.kdg.platformbackend.shop.domain.identifiers;

import be.kdg.platformbackend.shared.domain.NotFoundException;
import org.springframework.util.Assert;

import java.util.UUID;

public record AchievementId(UUID id) {
    public AchievementId {
        Assert.notNull(id, "AchievementId must not be null");
    }

    public NotFoundException notFound() {
        return new NotFoundException("Achievement [" + id + "] not found");
    }
}
