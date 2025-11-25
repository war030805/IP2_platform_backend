package be.kdg.platformbackend.lobby.domain;

import org.springframework.util.Assert;

import java.util.UUID;

public record LobbyId(UUID id) {
    public LobbyId {
        Assert.notNull(id, "Lobby id must not be null");
    }
}
