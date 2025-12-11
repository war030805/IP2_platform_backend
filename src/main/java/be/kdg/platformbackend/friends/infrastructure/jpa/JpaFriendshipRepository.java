package be.kdg.platformbackend.friends.infrastructure.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface JpaFriendshipRepository extends JpaRepository<JpaFriendshipEntity, UUID> {
    List<JpaFriendshipEntity> findByUserAIdOrUserBId(UUID userAId, UUID userBId);

    boolean existsByUserAIdAndUserBId(UUID id, UUID ohterId);
}
