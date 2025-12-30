package be.kdg.platformbackend.lobby.infrastructure.jpa;

import be.kdg.platformbackend.lobby.domain.Lobby;
import be.kdg.platformbackend.lobby.domain.LobbyId;
import be.kdg.platformbackend.lobby.domain.LobbyStatus;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.user.domain.UserId;
import jakarta.persistence.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Entity
@Table(name = "lobbies")
public class JpaLobbyEntity {
    @Id
    private UUID id;
    @Column(nullable = false)
    private UUID gameId;
    @Column(nullable = false)
    private UUID host;

    @ElementCollection
    private List<UUID> members;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private LobbyStatus status;


    private int maxPlayers;
    private int minPlayers;

    private String toGameUrl;

    private boolean privateLobby;

    private int botCount;

    protected JpaLobbyEntity() {}

    public JpaLobbyEntity(UUID id, UUID gameId, UUID host, List<UUID> members, LobbyStatus status, int maxPlayers,
                          int minPlayers, String toGameUrl, boolean privateLobby, int botCount) {
        this.id = id;
        this.gameId = gameId;
        this.host = host;
        this.members = members;
        this.status = status;
        this.maxPlayers = maxPlayers;
        this.minPlayers = minPlayers;
        this.toGameUrl = toGameUrl;
        this.privateLobby=privateLobby;
        this.botCount = botCount;
    }

    public Lobby toDomain(){
        return new Lobby(
                new LobbyId(this.id),
                new GameId(this.gameId),
                new UserId(this.host),
                this.status,
                maxPlayers,
                minPlayers,
                members.stream()
                        .map(UserId::new)
                        .collect(Collectors.toSet()),
                toGameUrl,
                privateLobby,
                botCount
        );
    }

    public static JpaLobbyEntity fromDomain(Lobby lobby) {
        return new JpaLobbyEntity(
                lobby.getId().id(),
                lobby.getGameId().id(),
                lobby.getHost().id(),
                lobby.getMembers().stream().map(UserId::id).toList(),
                lobby.getStatus(),
                lobby.getMaxPlayers(),
                lobby.getMinPlayers(),
                lobby.getToGameUrl(),
                lobby.isPrivateLobby(),
                lobby.getBotCount()
        );
    }

    public void update(Lobby lobby){
        this.status = lobby.getStatus();
    }
}
