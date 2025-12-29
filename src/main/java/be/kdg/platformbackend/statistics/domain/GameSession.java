package be.kdg.platformbackend.statistics.domain;

import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.user.domain.UserId;
import lombok.Getter;
import org.jmolecules.ddd.annotation.Entity;
import org.springframework.data.annotation.Id;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Getter
public class GameSession {
    @Id
    private final SessionId id;
    private final GameId gameId;
    private List<UserId> participantIds;
    private final LocalDateTime startTime;
    private LocalDateTime endTime;
    private UserId winnerId;
    private GameSessionStatus status;

    public GameSession(SessionId id, GameId gameId, List<UserId> participantIds, LocalDateTime startTime, LocalDateTime endTime, UserId winnerId, GameSessionStatus status) {
        this.id = id;
        this.gameId = gameId;
        this.participantIds = participantIds;
        this.startTime = startTime;
        this.endTime = endTime;
        this.winnerId = winnerId;
        this.status = status;
    }

    public void updateParticipants(List<UserId> validatedParticipants) {
        this.participantIds = validatedParticipants;
    }

    public void updateStatus(GameSessionStatus status) {
        this.status = status;
    }

    public void endSession(LocalDateTime parse) {
        this.endTime = parse;
    }

    public void assignWinner(UserId userId) {
        this.winnerId = userId;
    }
}
