package be.kdg.platformbackend.library.infrastructure.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JpaOwnedGameRepository extends JpaRepository<JpaOwnedGameEntity, UUID> {
    @Query("""
            SELECT og
            FROM JpaOwnedGameEntity og
            WHERE og.id.userId= :userId AND og.id.GameId= :gameId
            """)
    Optional<JpaOwnedGameEntity> findByGameIdAndUserId(UUID gameId, UUID userId);

    @Query("""
            SELECT og
            FROM JpaOwnedGameEntity og
            WHERE og.id.userId= :userId
            """)
    Optional<List<JpaOwnedGameEntity>> findByUserId(UUID userId);
}
