package be.kdg.platformbackend.statistics.infrastructure;

import be.kdg.platformbackend.statistics.domain.GameSession;
import be.kdg.platformbackend.statistics.domain.GameSessionRepository;
import be.kdg.platformbackend.statistics.domain.SessionId;
import be.kdg.platformbackend.statistics.infrastructure.jpa.JpaGameSessionEntity;
import be.kdg.platformbackend.statistics.infrastructure.jpa.JpaGameSessionRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class DbGameSessionRepository implements GameSessionRepository {
    private final JpaGameSessionRepository jpaGameSessionRepository;

    public DbGameSessionRepository(JpaGameSessionRepository jpaGameSessionRepository) {
        this.jpaGameSessionRepository = jpaGameSessionRepository;
    }

    @Override
    public void save(GameSession gameSession) {
        jpaGameSessionRepository.save(JpaGameSessionEntity.fromDomain(gameSession));
    }

    @Override
    public Optional<GameSession> findById(SessionId sessionId) {
        return jpaGameSessionRepository.findById(sessionId.id())
                .map(JpaGameSessionEntity::toDomain);
    }
}
