package be.kdg.platformbackend.shop.domain.identifiers;

import be.kdg.platformbackend.shared.domain.NotFoundException;
import org.springframework.util.Assert;

import java.util.UUID;

public record AchievementId(UUID id) {
    public AchievementId {
        Assert.notNull(id, "AchievementId must not be null");
    }

    public static AchievementId random() {
        return new AchievementId(UUID.randomUUID());
    }

    public RuntimeException notFound() {
        return new NotFoundException("Achievement with id [ "+ id +" ]  not found");
    }
}
