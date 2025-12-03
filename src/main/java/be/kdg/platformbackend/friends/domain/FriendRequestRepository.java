package be.kdg.platformbackend.friends.domain;

import be.kdg.platformbackend.friends.domain.id.FriendRequestId;
import be.kdg.platformbackend.user.domain.UserId;

import java.util.List;
import java.util.Optional;

public interface FriendRequestRepository {
    List<FriendRequest> getReceivedFriendRequestsByUserId(UserId userId);

    Optional<FriendRequest> findById(FriendRequestId friendRequestId);

    void deleteRequest(FriendRequestId friendRequestId);

    void addRequest(FriendRequest request);

    boolean existsBySenderAndReceiver(UserId senderUserId, UserId receiverUserId);
}
