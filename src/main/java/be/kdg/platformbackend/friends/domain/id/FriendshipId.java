package be.kdg.platformbackend.friends.domain.id;

import be.kdg.platformbackend.shared.domain.NotFoundException;
import be.kdg.platformbackend.shared.domain.NotFoundThrower;
import org.springframework.util.Assert;

import java.util.UUID;

public record FriendshipId(UUID id) implements NotFoundThrower {
    public FriendshipId {
        Assert.notNull(id, "Friendship id must not be null");
    }

    @Override
    public String notFoundMessage() {
        return NotFoundException.createNotFoundMessageFromNameAndId("Friendship", id);
    }
}