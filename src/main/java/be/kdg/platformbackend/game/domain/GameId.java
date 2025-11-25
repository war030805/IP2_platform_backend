package be.kdg.platformbackend.game.domain;

import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

import java.util.UUID;

@ValueObject
public record GameId(UUID id) {
    public GameId {
        Assert.notNull(id, "Id cannot be null");
    }

    public static GameId random() {
        return new GameId(UUID.randomUUID());
    }
}