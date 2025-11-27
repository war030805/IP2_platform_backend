package be.kdg.platformbackend.shop.domain.identifiers;

import be.kdg.platformbackend.shared.domain.NotFoundException;
import org.springframework.util.Assert;

import java.util.UUID;

public record GameId(UUID id) {
    public GameId {
        Assert.notNull(id, "GameId must not be null");
    }

    public NotFoundException notFound() {
        return new NotFoundException("Game with id [ "+ id +" ]  not found");
    }
}
