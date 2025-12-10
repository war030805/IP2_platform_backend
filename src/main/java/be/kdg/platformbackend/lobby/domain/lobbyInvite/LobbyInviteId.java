package be.kdg.platformbackend.lobby.domain.lobbyInvite;

import be.kdg.platformbackend.shared.domain.NotFoundException;
import be.kdg.platformbackend.shared.domain.NotFoundThrower;
import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

import java.util.UUID;

@ValueObject
public record LobbyInviteId(UUID id) implements NotFoundThrower {
    public LobbyInviteId {
        Assert.notNull(id, "Id cannot be null");
    }

    public static LobbyInviteId random() {
        return new LobbyInviteId(UUID.randomUUID());
    }

    @Override
    public String notFoundMessage() {
        return NotFoundException.createNotFoundMessageFromNameAndId("lobby-invite", id);
    }
}