package be.kdg.platformbackend.shop.domain.identifiers;

import be.kdg.platformbackend.shared.domain.NotFoundException;
import be.kdg.platformbackend.shared.domain.NotFoundThrower;
import org.springframework.util.Assert;

import java.util.UUID;

public record GameId(UUID id) implements NotFoundThrower {
    public GameId {
        Assert.notNull(id, "GameId must not be null");
    }

    public static GameId random() {
        return new GameId(UUID.randomUUID());
    }

    public static GameId createFromString(String s) {
        return new GameId(UUID.fromString(s));
    }

    @Override
    public String notFoundMessage() {
        return NotFoundException.createNotFoundMessageFromNameAndId("message", id);
    }
}
