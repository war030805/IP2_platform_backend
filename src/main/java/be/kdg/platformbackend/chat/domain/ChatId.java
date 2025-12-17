package be.kdg.platformbackend.chat.domain;

import be.kdg.platformbackend.friends.domain.id.FriendshipId;
import be.kdg.platformbackend.lobby.domain.LobbyId;
import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

import java.util.UUID;

@ValueObject
public record ChatId(UUID id) {
    public ChatId {
        Assert.notNull(id, "Id cannot be null");
    }

    public static ChatId createFromId(FriendshipId friendshipId) {
        return new ChatId(friendshipId.id());
    }

    public static ChatId createFromId(LobbyId lobbyId) {
        return new ChatId(lobbyId.id());
    }
}