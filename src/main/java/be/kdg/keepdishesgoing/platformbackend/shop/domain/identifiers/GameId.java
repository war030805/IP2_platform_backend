package be.kdg.keepdishesgoing.platformbackend.shop.domain.identifiers;

import org.springframework.util.Assert;

import java.util.UUID;

public record GameId(UUID id) {
    public GameId {
        Assert.notNull(id, "GameId must not be null");
    }
}
