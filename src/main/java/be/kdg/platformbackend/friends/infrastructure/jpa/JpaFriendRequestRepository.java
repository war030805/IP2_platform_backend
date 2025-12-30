package be.kdg.platformbackend.friends.infrastructure.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface JpaFriendRequestRepository extends JpaRepository<JpaFriendRequestEntity, UUID> {
    List<JpaFriendRequestEntity> findByReceiver(UUID id);

    boolean existsBySenderAndReceiver(UUID sender, UUID receiver);
}
