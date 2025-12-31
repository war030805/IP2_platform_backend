package be.kdg.platformbackend.statistics.domain;

import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.user.domain.UserId;

import java.util.List;
import java.util.Optional;

public interface GameSessionRepository {
    void save(GameSession gameSession);

    Optional<GameSession> findById(SessionId sessionId);

    List<GameSession> findByGameIdAndParticipantId(GameId gameId, UserId userId);

    List<GameSession> findByParticipantId(UserId userId);
}
