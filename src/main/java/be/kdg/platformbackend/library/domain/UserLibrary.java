package be.kdg.platformbackend.library.domain;


import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import lombok.Getter;
import org.jmolecules.ddd.annotation.Entity;

@Getter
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

}
