package be.kdg.platformbackend.lobby.domain;

import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.user.domain.UserId;
import lombok.Getter;

import java.util.Set;

@Getter
public class Lobby {
    private final LobbyId id;
    private final GameId gameId;
    private final UserId host; // player who makes lobby will always be playerOne
    private LobbyStatus status;
    private final int maxPlayers;
    private final int minPlayers;

    private final Set<UserId> members;

    public Lobby(LobbyId id, GameId gameId, UserId Host, LobbyStatus status, int maxPlayers, int minPlayers, Set<UserId> members) {
        this.id = id;
        this.gameId = gameId;
        this.host = Host;
        this.status = status;
        this.maxPlayers = maxPlayers;
        this.minPlayers = minPlayers;
        this.members = members;
    }

    public void join(UserId userId) {
        //de plus 1 voor de host
        if (members.size()+1==maxPlayers) {
            throw new LobbyException("Lobby is full");
        }
        if (members.contains(userId) || this.host.equals(userId)) {
            throw new LobbyException("member is already in lobby");
        }
        members.add(userId);
    }

    public void startGame() {
        if (members.size()+1<minPlayers) {
            throw new LobbyException("Lobby not enough members");
        }
        if (!status.equals(LobbyStatus.AWAITING_PLAYERS)) {
            throw new LobbyException("lobby already started");
        }
    }
}
