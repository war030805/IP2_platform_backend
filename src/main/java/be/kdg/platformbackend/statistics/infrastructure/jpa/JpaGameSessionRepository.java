package be.kdg.platformbackend.statistics.infrastructure.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface JpaGameSessionRepository extends JpaRepository<JpaGameSessionEntity, UUID> {
    List<JpaGameSessionEntity> findByGameIdAndParticipantIdsContaining(UUID id, UUID id1);

    List<JpaGameSessionEntity> findByParticipantIdsContainingAndEndTimeIsNotNull(UUID id);
}
