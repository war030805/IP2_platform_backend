package be.kdg.platformbackend.friends.infrastructure;

import be.kdg.platformbackend.friends.domain.FriendRequest;
import be.kdg.platformbackend.friends.domain.FriendRequestRepository;
import be.kdg.platformbackend.friends.domain.id.FriendRequestId;
import be.kdg.platformbackend.friends.infrastructure.jpa.JpaFriendRequestEntity;
import be.kdg.platformbackend.friends.infrastructure.jpa.JpaFriendRequestRepository;
import be.kdg.platformbackend.user.domain.UserId;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class DbFriendRequestRepository implements FriendRequestRepository {
    private final JpaFriendRequestRepository jpaFriendRequestRepository;

    public DbFriendRequestRepository(JpaFriendRequestRepository jpaFriendRequestRepository) {
        this.jpaFriendRequestRepository = jpaFriendRequestRepository;
    }

    @Override
    public List<FriendRequest> getReceivedFriendRequestsByUserId(UserId userId) {
        return jpaFriendRequestRepository.findByReceiver(userId.id()).stream().map(JpaFriendRequestEntity::toDomain).toList();
    }

    @Override
    public Optional<FriendRequest> findById(FriendRequestId friendRequestId) {
        return jpaFriendRequestRepository.findById(friendRequestId.id())
                .map(JpaFriendRequestEntity::toDomain);
    }

    @Override
    public void deleteRequest(FriendRequestId friendRequestId) {
        jpaFriendRequestRepository.deleteById(friendRequestId.id());
    }

    @Override
    public void addRequest(FriendRequest request) {
        var jpaRequest = JpaFriendRequestEntity.fromDomain(request);
        jpaFriendRequestRepository.save(jpaRequest);
    }

    @Override
    public boolean existsBySenderAndReceiver(UserId senderUserId, UserId receiverUserId) {
        return jpaFriendRequestRepository.existsBySenderAndReceiver(senderUserId.id(), receiverUserId.id());
    }
}
