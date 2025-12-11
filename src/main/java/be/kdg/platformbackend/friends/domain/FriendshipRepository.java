package be.kdg.platformbackend.friends.domain;

import be.kdg.platformbackend.friends.domain.id.FriendshipId;
import be.kdg.platformbackend.user.domain.UserId;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FriendshipRepository {
    List<Friendship> getFriendshipByUserId(UUID userId);

    void addFriendship(Friendship friendship);

    Optional<Friendship> getFriendshipById(FriendshipId friendshipId);

    void deleteFriendship(Friendship friendship);

    boolean existsByUsers(UserId userId, UserId otherUserId);
}
