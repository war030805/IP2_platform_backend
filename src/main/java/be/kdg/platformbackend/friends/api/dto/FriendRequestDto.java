package be.kdg.platformbackend.friends.api.dto;

import be.kdg.platformbackend.friends.domain.FriendRequest;
import be.kdg.platformbackend.user.api.UserDto;
import be.kdg.platformbackend.user.domain.User;

import java.time.LocalDateTime;
import java.util.UUID;

public record FriendRequestDto(String id, UserDto sender, UserDto receiver, LocalDateTime createdAt, int mutualFriends) {
    public static FriendRequestDto from (FriendRequest friendRequest, User sender, User receiver, int mutualFriends) {
        return new FriendRequestDto(
                friendRequest.getId().id().toString(),
                UserDto.from(sender),
                UserDto.from(receiver),
                friendRequest.getCreatedAt(),
                mutualFriends
        );
    }
}
