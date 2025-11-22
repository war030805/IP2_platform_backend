package be.kdg.keepdishesgoing.platformbackend.shop.domain.identifiers;

import org.springframework.util.Assert;

import java.util.UUID;

public record UserFavoriteId(UUID id) {
    public UserFavoriteId{
        Assert.notNull(id, "UserFavoriteId must not be null");
    }
}
