package be.kdg.platformbackend.friends.domain.id;

import be.kdg.platformbackend.shared.domain.NotFoundThrower;
import org.springframework.util.Assert;

import java.util.UUID;

public record FriendRequestId(UUID id) {
    public FriendRequestId {
        Assert.notNull(id, "FriendRequest id must not be null");
    }
}
