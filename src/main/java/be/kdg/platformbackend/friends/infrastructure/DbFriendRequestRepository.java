package be.kdg.platformbackend.friends.infrastructure;

import be.kdg.platformbackend.friends.domain.FriendRequest;
import be.kdg.platformbackend.friends.domain.FriendRequestRepository;
import be.kdg.platformbackend.friends.infrastructure.jpa.JpaFriendRequestEntity;
import be.kdg.platformbackend.friends.infrastructure.jpa.JpaFriendRequestRepository;
import be.kdg.platformbackend.user.domain.UserId;
import org.springframework.stereotype.Repository;

import java.util.List;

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
}
