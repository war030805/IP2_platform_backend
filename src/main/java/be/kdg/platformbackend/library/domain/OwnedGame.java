package be.kdg.platformbackend.library.domain;

import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import lombok.Getter;

@Getter
public class OwnedGame {
    private final GameId gameId;
    private int hoursPlayed;

    public OwnedGame(GameId gameId, int hoursPlayed) {
        this.gameId = gameId;
        this.hoursPlayed = hoursPlayed;
    }

    public void updateHoursUserPlayedGame(int amountOfHours){
        this.hoursPlayed = amountOfHours;
    }
}
