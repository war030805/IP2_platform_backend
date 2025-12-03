package be.kdg.platformbackend.friends.domain;

import be.kdg.platformbackend.user.domain.UserId;

import java.util.List;

public interface FriendRequestRepository {
    List<FriendRequest> getReceivedFriendRequestsByUserId(UserId userId);
}
