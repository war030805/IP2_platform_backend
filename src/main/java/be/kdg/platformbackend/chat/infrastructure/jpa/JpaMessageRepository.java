package be.kdg.platformbackend.chat.infrastructure.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface JpaMessageRepository extends JpaRepository<JpaMessageEntity, UUID> {
    @Query("""
            SELECT m
            FROM JpaMessageEntity m
            where m.friendshipId= :friendshipId
            ORDER BY m.sendTime ASC
            """)
    List<JpaMessageEntity> findAllByFriendshipId(UUID friendshipId);
}
