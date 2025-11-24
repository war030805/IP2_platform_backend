package be.kdg.platformbackend.library.infrastructure.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JpaOwnedGameRepository extends JpaRepository<JpaOwnedGameEntity, UUID> {
    Optional<JpaOwnedGameEntity> findByGameIdAndUserId(UUID gameId, UUID userId);
    Optional<List<JpaOwnedGameEntity>> findByUserId(UUID userId);
}
