package be.kdg.platformbackend.chat.infrastructure.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface JpaMessageRepository extends JpaRepository<JpaMessageEntity, UUID> {
    List<JpaMessageEntity> findAllByFriendshipId(UUID friendshipId);
}
