package be.kdg.platformbackend.friends.api.dto;

import be.kdg.platformbackend.friends.domain.Friendship;

import java.time.LocalDateTime;

public record FriendshipDto (String userId, String userId2, LocalDateTime createdAt) {
    public static FriendshipDto from(Friendship friendship){
        return new FriendshipDto(
                friendship.getUserA().id().toString(),
                friendship.getUserB().id().toString(),
                friendship.getCreatedAt()
        );
    }

}
