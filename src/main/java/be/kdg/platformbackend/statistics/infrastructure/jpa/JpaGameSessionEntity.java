package be.kdg.platformbackend.statistics.infrastructure.jpa;

import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.statistics.domain.GameSession;
import be.kdg.platformbackend.statistics.domain.GameSessionStatus;
import be.kdg.platformbackend.statistics.domain.SessionId;
import be.kdg.platformbackend.user.domain.UserId;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "game_sessions")
public class JpaGameSessionEntity {
    @Id
    private UUID sessionId;
    private UUID gameId;
    @ElementCollection
    private List<UUID> participantIds;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private UUID winnerId;
    @Enumerated(EnumType.STRING)
    private GameSessionStatus status;

    public JpaGameSessionEntity() {
    } // for JPA

    public JpaGameSessionEntity(UUID sessionId, UUID gameId, List<UUID> participantIds, LocalDateTime startTime, LocalDateTime endTime, UUID winnerId, GameSessionStatus status) {
        this.sessionId = sessionId;
        this.gameId = gameId;
        this.participantIds = participantIds;
        this.startTime = startTime;
        this.endTime = endTime;
        this.winnerId = winnerId;
        this.status = status;
    }

    public static JpaGameSessionEntity fromDomain(GameSession gameSession) {
        return new JpaGameSessionEntity(
                gameSession.getId().id(),
                gameSession.getGameId().id(),
                gameSession.getParticipantIds().stream()
                        .map(UserId::id)
                        .toList(),
                gameSession.getStartTime(),
                gameSession.getEndTime(),
                gameSession.getWinnerId() != null ? gameSession.getWinnerId().id() : null,
                gameSession.getStatus()
        );
    }

    public GameSession toDomain() {
        return new GameSession(
                new SessionId(this.sessionId),
                new GameId(this.gameId),
                this.participantIds.stream()
                        .map(UserId::new)
                        .toList(),
                this.startTime,
                this.endTime,
                this.winnerId != null ? new UserId(this.winnerId) : null,
                this.status
        );
    }
}
