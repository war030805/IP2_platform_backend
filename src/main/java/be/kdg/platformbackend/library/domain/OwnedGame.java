package be.kdg.platformbackend.library.domain;

import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class OwnedGame {
    private final GameId gameId;
    private int hoursPlayed;
    private LocalDateTime lastPlayedTime;

    public OwnedGame(GameId gameId, int hoursPlayed, LocalDateTime lastPlayedTime) {
        this.gameId = gameId;
        this.hoursPlayed = hoursPlayed;
        this.lastPlayedTime= lastPlayedTime;
    }

    public void updateHoursUserPlayedGame(int amountOfHours){
        this.hoursPlayed = amountOfHours;
        this.lastPlayedTime=LocalDateTime.now();
    }
}
