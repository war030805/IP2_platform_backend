package be.kdg.platformbackend.friends.domain.id;

import org.springframework.util.Assert;

import java.util.UUID;

public record FriendshipId(UUID id) {
    public FriendshipId {
        Assert.notNull(id, "Friendship id must not be null");
    }
}