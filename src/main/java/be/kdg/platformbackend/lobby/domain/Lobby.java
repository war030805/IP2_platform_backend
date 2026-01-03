package be.kdg.platformbackend.lobby.domain;

import be.kdg.platformbackend.library.api.dto.GameStart;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.user.domain.UserId;
import lombok.Getter;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Getter
public class Lobby {
    private final LobbyId id;
    private final GameId gameId;
    private UserId host; // player who makes lobby will always be playerOne
    private LobbyStatus status;
    private final int maxPlayers;
    private final int minPlayers;

    private final Set<UserId> members;

    private String toGameUrl;

    private boolean privateLobby;
    private int botCount = 0;

    public Lobby(LobbyId id, GameId gameId, UserId host, LobbyStatus status, int maxPlayers, int minPlayers,
                 Set<UserId> members, String toGameUrl, boolean privateLobby, int botCount) {
        this.id = id;
        this.gameId = gameId;
        this.host = host;
        this.status = status;
        this.maxPlayers = maxPlayers;
        this.minPlayers = minPlayers;
        this.members = new HashSet<>(members);
        this.toGameUrl = toGameUrl;
        this.privateLobby= privateLobby;
        this.botCount = botCount;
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

    public Lobby(LobbyId id, GameId gameId, UserId host, int maxPlayers, int minPlayers, String toGameUrl) {
        this.id = id;
        this.gameId = gameId;
        this.host = host;
        this.maxPlayers = maxPlayers;
        this.minPlayers = minPlayers;
        this.status = LobbyStatus.AWAITING_PLAYERS;
        this.members = new HashSet<>();
        privateLobby=false;
        this.toGameUrl = toGameUrl;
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
        if (members.size() + 1 + botCount < minPlayers) {
            throw new LobbyException("Lobby not enough members (including bots)");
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

    /**
     * gaat de user uit de lobby verwijderen
     * @param userId de userId die weg gaat
     * @return een boolean die bepaalt dat de lobby verwijderd moet worden
     */
    public boolean leave(UserId userId) {
        if (!isPartOfLobby(userId)) {
            throw new LobbyException("user is not part of lobby");
        }

        if (members.remove(userId)) {
            return false;
        }

        //we weten dat het de host moet zijn
        var newHostOptional=members.stream()
                .findAny();

        //als er geen newhost is de members leeg
        if (newHostOptional.isEmpty()) {
            host=null;
            return true;
        }

        var newHost= newHostOptional.get();

        members.remove(newHost);

        host=newHost;

        return false;
    }

    public List<UserId> getMembersWithHost() {
        List<UserId> allMembers = new ArrayList<>(this.members.stream().toList());
        allMembers.add(host);

        for (int i = 0; i < botCount; i++) {
            allMembers.add(null);
        }

        return allMembers;
    }

    public void addBot() {
        if (members.size() + 1 + botCount >= maxPlayers) {
            throw new LobbyException("Lobby is full, cannot add bot");
        }
        botCount++;
    }

    public void removeBot() {
        if (botCount <= 0) {
            throw new LobbyException("No bots to remove");
        }
        botCount--;
    }
}
