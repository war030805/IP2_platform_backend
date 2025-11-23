package be.kdg.platformbackend.library.domain;


import be.kdg.platformbackend.game.domain.GameId;
import org.jmolecules.ddd.annotation.Entity;

@Entity
public class UserLibrary {
    private GameId gameId;

    private int hoursPlayed;

    public UserLibrary(GameId gameId, int hoursPlayed) {
        this.gameId = gameId;
        this.hoursPlayed = hoursPlayed;
    }

    public UserLibrary(GameId gameId) {
        this.gameId = gameId;
        this.hoursPlayed = 0;
    }

    public int getHoursPlayed() {
        return hoursPlayed;
    }

    public GameId getGameId() {
        return gameId;
    }
}
