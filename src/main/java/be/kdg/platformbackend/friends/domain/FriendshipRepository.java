package be.kdg.platformbackend.friends.domain;

import java.util.List;
import java.util.UUID;

public interface FriendshipRepository {
    List<Friendship> getFriendshipByUserId(UUID userId);

    void addFriendship(Friendship friendship);
}
