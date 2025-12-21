package be.kdg.platformbackend.lobby.application.lobbyEventPublisher;

import be.kdg.platformbackend.chat.application.event.SystemMessageEvent;
import be.kdg.platformbackend.chat.domain.ChatId;
import be.kdg.platformbackend.chat.domain.ChatType;
import be.kdg.platformbackend.lobby.application.events.LobbyRemovedEvent;
import be.kdg.platformbackend.lobby.domain.Lobby;
import be.kdg.platformbackend.lobby.domain.LobbyId;
import be.kdg.platformbackend.user.domain.User;
import be.kdg.platformbackend.user.domain.UserId;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class LobbyEventPublisher {

    private final ApplicationEventPublisher applicationEventPublisher;

    public LobbyEventPublisher(ApplicationEventPublisher applicationEventPublisher) {
        this.applicationEventPublisher = applicationEventPublisher;
    }

    public void lobbyRemovedEventPublisher(LobbyId lobbyId) {
        applicationEventPublisher.publishEvent(new LobbyRemovedEvent(this, lobbyId));
    }

    public void playerLeftLobbyEventPublisher(Lobby lobby, User leaver, User currentHostUser, UserId lastHost) {
        boolean hostLeft=lastHost.equals(leaver.getId());

        String message;
        if (hostLeft) {
            message= String.format("the host (%s) left and a new host is assigned (%s)",
                    leaver.getDisplayName(), currentHostUser.getDisplayName());
        } else {
            message= String.format("%s left the lobby", leaver.getDisplayName());
        }

        applicationEventPublisher.publishEvent(
                new SystemMessageEvent(
                        this,
                        message,
                        ChatId.createFromId(lobby.getId()),
                        ChatType.LOBBY)
        );
    }

    public void lobbyStartgame(Lobby lobby) {
        applicationEventPublisher.publishEvent(
                new SystemMessageEvent(
                        this,
                        "starting game",
                        ChatId.createFromId(lobby.getId()),
                        ChatType.LOBBY)
        );
    }

    public void userJoinedLobby(Lobby lobby, User user) {
        applicationEventPublisher.publishEvent(
                new SystemMessageEvent(
                        this,
                        String.format("%s joind lobby", user.getDisplayName()),
                        ChatId.createFromId(lobby.getId()),
                        ChatType.LOBBY)
        );
    }

    public void lobbySetPrivateEvent(Lobby lobby) {
        applicationEventPublisher.publishEvent(
                new SystemMessageEvent(
                        this,
                        "lobby is now private",
                        ChatId.createFromId(lobby.getId()),
                        ChatType.LOBBY)
        );
    }

    public void lobbySetPublicEvent(Lobby lobby) {
        applicationEventPublisher.publishEvent(
                new SystemMessageEvent(
                        this,
                        "lobby is now public",
                        ChatId.createFromId(lobby.getId()),
                        ChatType.LOBBY)
        );
    }
}
