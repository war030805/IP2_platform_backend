package be.kdg.platformbackend.statistics.infrastructure.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface JpaGameSessionRepository extends JpaRepository<JpaGameSessionEntity, UUID> {
}
