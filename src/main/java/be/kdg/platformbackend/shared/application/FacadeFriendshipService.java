package be.kdg.platformbackend.shared.application;

import be.kdg.platformbackend.friends.domain.Friendship;
import be.kdg.platformbackend.friends.domain.id.FriendshipId;
import be.kdg.platformbackend.user.domain.UserId;

import java.util.Optional;

public interface FacadeFriendshipService {
    Optional<Boolean> areFriendsOptional(FriendshipId friendshipId, UserId posMember);
    boolean areFriends(UserId user1, UserId user2);

    Optional<Friendship> findByIdOptional(FriendshipId friendshipId);
}
