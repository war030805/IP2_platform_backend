package be.kdg.platformbackend.library.domain;

import org.springframework.util.Assert;

import java.util.UUID;

public record OwnedGameId(UUID id) {
    public OwnedGameId {
        Assert.notNull(id, "id must not be null");
    }
}
