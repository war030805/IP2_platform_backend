package be.kdg.platformbackend.lobby.domain;

import be.kdg.platformbackend.shared.domain.NotFoundException;
import be.kdg.platformbackend.shared.domain.NotFoundThrower;
import org.springframework.util.Assert;

import java.util.UUID;

public record LobbyId(UUID id) implements NotFoundThrower {
    public LobbyId {
        Assert.notNull(id, "Lobby id must not be null");
    }

    @Override
    public String notFoundMessage() {
        return NotFoundException.createNotFoundMessageFromNameAndId("lobby", id);
    }
}
