package be.kdg.platformbackend.lobby.domain;

import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.user.domain.UserId;
import lombok.Getter;

@Getter
public class Lobby {
    private final LobbyId id;
    private final GameId gameId;
    private final UserId Host; // player who makes lobby will always be playerOne
    private UserId playerTwo;
    private LobbyStatus status;


    public Lobby(LobbyId id, GameId gameId, UserId Host, UserId playerTwo, LobbyStatus status) {
        this.id = id;
        this.gameId = gameId;
        this.Host = Host;
        this.playerTwo = playerTwo;
        this.status = status;
    }
    public void assignPlayerTwo(UserId playerTwo) {
        this.playerTwo = playerTwo;
    }
}
