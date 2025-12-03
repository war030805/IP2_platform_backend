package be.kdg.platformbackend.friends.api.dto;

import be.kdg.platformbackend.friends.domain.Friendship;
import be.kdg.platformbackend.user.api.UserDto;
import be.kdg.platformbackend.user.domain.User;

import java.time.LocalDateTime;

public record FriendshipDto (UserDto userA, UserDto userB, LocalDateTime createdAt) {
    public static FriendshipDto from(Friendship friendship, User userA, User userB){
        return new FriendshipDto(
                UserDto.from(userA),
                UserDto.from(userB),
                friendship.getCreatedAt()
        );
    }

}
