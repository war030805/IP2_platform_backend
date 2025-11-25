package be.kdg.platformbackend.lobby.infrastructure.jpa;

import be.kdg.platformbackend.lobby.domain.Lobby;
import be.kdg.platformbackend.lobby.domain.LobbyId;
import be.kdg.platformbackend.lobby.domain.LobbyStatus;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.user.domain.UserId;
import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "lobbies")
public class JpaLobbyEntity {
    @Id
    private UUID id;
    @Column(nullable = false)
    private UUID gameId;
    @Column(nullable = false)
    private UUID host;
    private UUID playerTwo;
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private LobbyStatus status;

    protected JpaLobbyEntity() {}

    public JpaLobbyEntity(UUID id, UUID gameId, UUID host, UUID playerTwo, LobbyStatus status) {
        this.id = id;
        this.gameId = gameId;
        this.host = host;
        this.playerTwo = playerTwo;
        this.status = status;
    }

    public Lobby toDomain(){
        return new Lobby(
                new LobbyId(this.id),
                new GameId(this.gameId),
                new UserId(this.host),
                this.playerTwo != null ? new UserId(this.playerTwo) : null,
                this.status
        );
    }

    public static JpaLobbyEntity fromDomain(Lobby lobby){
        return new JpaLobbyEntity(
                lobby.getId().id(),
                lobby.getGameId().id(),
                lobby.getHost().id(),
                lobby.getPlayerTwo() != null ? lobby.getPlayerTwo().id() : null,
                lobby.getStatus()
        );
    }

    public void update(Lobby lobby){
        this.playerTwo = lobby.getPlayerTwo() != null ? lobby.getPlayerTwo().id() : null;
        this.status = lobby.getStatus();
    }
}
