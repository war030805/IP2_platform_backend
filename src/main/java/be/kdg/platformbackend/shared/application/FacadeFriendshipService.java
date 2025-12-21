package be.kdg.platformbackend.shared.application;

import be.kdg.platformbackend.friends.domain.Friendship;
import be.kdg.platformbackend.friends.domain.id.FriendshipId;
import be.kdg.platformbackend.user.domain.UserId;

import java.util.Optional;

public interface FacadeFriendshipService {
    Optional<Boolean> areFriendsOptional(FriendshipId friendshipId, UserId posMember);

    Optional<Friendship> findByIdOptional(FriendshipId friendshipId);
}
