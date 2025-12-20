package be.kdg.platformbackend.lobby.domain;

import be.kdg.platformbackend.library.api.dto.GameStart;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.user.domain.UserId;
import lombok.Getter;

import java.util.HashSet;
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

    private String toGameUrl;

    private boolean privateLobby;

    public Lobby(LobbyId id, GameId gameId, UserId Host, LobbyStatus status, int maxPlayers, int minPlayers,
                 Set<UserId> members, String toGameUrl, boolean privateLobby) {
        this.id = id;
        this.gameId = gameId;
        this.host = Host;
        this.status = status;
        this.maxPlayers = maxPlayers;
        this.minPlayers = minPlayers;
        this.members = members;
        this.toGameUrl = toGameUrl;
        this.privateLobby= privateLobby;
    }

    public Lobby(LobbyId id, GameId gameId, UserId host, int maxPlayers, int minPlayers) {
        this.id = id;
        this.gameId = gameId;
        this.host = host;
        this.maxPlayers = maxPlayers;
        this.minPlayers = minPlayers;
        this.status = LobbyStatus.AWAITING_PLAYERS;
        this.members = new HashSet<>();
        privateLobby=false;
    }

    public void join(UserId userId) {
        //de plus 1 voor de hostId
        if (members.size()+1==maxPlayers) {
            throw new LobbyException("Lobby is full");
        }
        if (members.contains(userId) || this.host.equals(userId)) {
            throw new LobbyException("member is already in lobby");
        }
        members.add(userId);
    }

    public void canStartGame() {
        if (members.size()+1<minPlayers) {
            throw new LobbyException("Lobby not enough members");
        }
        if (!status.equals(LobbyStatus.AWAITING_PLAYERS)) {
            throw new LobbyException("lobby already started");
        }
    }

    public void canStartGame(GameStart gameStart) {
        canStartGame();
        toGameUrl=gameStart.urlFrontEnd();
        this.status = LobbyStatus.PLAYING;
    }

    public boolean isPartOfLobby(UserId posMember) {
        return members.contains(posMember) || host.equals(posMember);
    }

    public void setPrivate(UserId host) {
        if (!this.host.equals(host)) {
            throw new LobbyException(host.id()+" is not the host only the host can change a setting");
        }
        privateLobby=true;
    }

    public void setPublic(UserId host) {
        if (!this.host.equals(host)) {
            throw new LobbyException(host.id()+" is not the host only the host can change a setting");
        }
        privateLobby=false;
    }
}
