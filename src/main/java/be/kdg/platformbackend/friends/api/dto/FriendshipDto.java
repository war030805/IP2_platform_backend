package be.kdg.platformbackend.friends.api.dto;

import be.kdg.platformbackend.friends.domain.Friendship;
import be.kdg.platformbackend.friends.domain.id.FriendshipId;
import be.kdg.platformbackend.user.api.dto.UserDto;
import be.kdg.platformbackend.user.domain.User;

import java.time.LocalDateTime;
import java.util.UUID;

public record FriendshipDto (FriendshipId friendshipId, UserDto userA, UserDto userB, LocalDateTime createdAt) {
    public static FriendshipDto from(Friendship friendship, User userA, User userB){
        return new FriendshipDto(
                friendship.getId(),
                UserDto.from(userA),
                UserDto.from(userB),
                friendship.getCreatedAt()
        );
    }
}
