package be.kdg.platformbackend.statistics.domain;

import java.util.Optional;

public interface GameSessionRepository {
    void save(GameSession gameSession);

    Optional<GameSession> findById(SessionId sessionId);
}
