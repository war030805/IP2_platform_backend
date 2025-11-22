package be.kdg.platformbackend.library.domain;

import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.user.domain.UserId;
import lombok.Getter;

@Getter
public class OwnedGame {
    private final OwnedGameId id;
    private final UserId userId;
    private final GameId gameId;
    private int hoursPlayed;

    public OwnedGame(OwnedGameId id, UserId userId, GameId gameId, int hoursPlayed) {
        this.id = id;
        this.userId = userId;
        this.gameId = gameId;
        this.hoursPlayed = hoursPlayed;
    }

    public void updateHoursUserPlayedGame(int amountOfHours){
        this.hoursPlayed = amountOfHours;
    }
}
