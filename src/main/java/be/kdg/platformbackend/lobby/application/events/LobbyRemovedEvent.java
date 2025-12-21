package be.kdg.platformbackend.lobby.application.events;

import be.kdg.platformbackend.lobby.domain.LobbyId;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class LobbyRemovedEvent extends ApplicationEvent {
    private final LobbyId lobbyId;

    public LobbyRemovedEvent(Object source, LobbyId lobbyId) {
        super(source);
        this.lobbyId = lobbyId;
    }
}
