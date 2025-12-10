package be.kdg.platformbackend.lobby.domain.lobbyInvite;

import be.kdg.platformbackend.lobby.domain.LobbyId;
import be.kdg.platformbackend.user.domain.UserId;
import lombok.Getter;
import org.jmolecules.ddd.annotation.Entity;

import java.time.LocalDateTime;

@Getter
@Entity
public class LobbyInvite {
    private final LobbyInviteId lobbyInviteId;
    private final LobbyId lobbyId;
    private final UserId invitedId;
    private final UserId inviterId;
    private final LocalDateTime inviteDateTime;
    private boolean accepted;
    private boolean seen;

    public LobbyInvite(LobbyInviteId lobbyInviteId, LobbyId lobbyId, UserId invitedId, UserId inviterId, LocalDateTime inviteDateTime, boolean accepted, boolean seen) {
        this.lobbyInviteId = lobbyInviteId;
        this.lobbyId = lobbyId;
        this.invitedId = invitedId;
        this.inviterId = inviterId;
        this.inviteDateTime = inviteDateTime;
        this.accepted = accepted;
        this.seen = seen;
    }

    public LobbyInvite(UserId invitedId, UserId inviterId, LobbyId lobbyId) {
        lobbyInviteId= LobbyInviteId.random();
        this.invitedId = invitedId;
        this.inviterId = inviterId;
        this.lobbyId = lobbyId;

        inviteDateTime= LocalDateTime.now();
    }

    public void alreadySeen() {
        if (seen) {
            throw new IllegalArgumentException("is already seen");
        }
        seen=true;
    }
}
