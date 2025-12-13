package be.kdg.platformbackend.lobby.infrastructure.jpa;

import be.kdg.platformbackend.lobby.domain.LobbyId;
import be.kdg.platformbackend.lobby.domain.lobbyInvite.LobbyInvite;
import be.kdg.platformbackend.lobby.domain.lobbyInvite.LobbyInviteId;
import be.kdg.platformbackend.user.domain.UserId;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "lobby_invites")
public class JpaLobbyInviteEntity {

    @Id
    private UUID id;

    @Column
    private UUID lobbyId;

    @Column
    private UUID invitedId;

    @Column
    private UUID inviterId;

    @Column
    private LocalDateTime inviteDateTime;

    @Column
    private boolean accepted;

    @Column
    private boolean seen;

    protected JpaLobbyInviteEntity() {
    } // for JPA

    public JpaLobbyInviteEntity(UUID id, UUID lobbyId, UUID invitedId, UUID inviterId, LocalDateTime inviteDateTime, boolean accepted, boolean seen) {
        this.id = id;
        this.lobbyId = lobbyId;
        this.invitedId = invitedId;
        this.inviterId = inviterId;
        this.inviteDateTime = inviteDateTime;
        this.accepted = accepted;
        this.seen = seen;
    }

    public static JpaLobbyInviteEntity fromDomain(LobbyInvite lobbyInvite) {
        return new JpaLobbyInviteEntity(
                lobbyInvite.getId().id(),
                lobbyInvite.getLobbyId().id(),
                lobbyInvite.getInvitedId().id(),
                lobbyInvite.getInviterId().id(),
                lobbyInvite.getInviteDateTime(),
                lobbyInvite.isAccepted(),
                lobbyInvite.isSeen()
        );
    }

    public LobbyInvite toDomain() {
        return new LobbyInvite(
                new LobbyInviteId(id),
                new LobbyId(lobbyId),
                new UserId(invitedId),
                new UserId(inviterId),
                inviteDateTime,
                accepted,
                seen
        );
    }
}
