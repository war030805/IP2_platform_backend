package be.kdg.platformbackend.lobby.application;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class LobbyScheduler {
    private final LobbyService lobbyService;

    public LobbyScheduler(LobbyService lobbyService) {
        this.lobbyService = lobbyService;
    }

    @Scheduled(fixedRate = 30000)
    public void checkStillInLobby() {
        lobbyService.checkMembersStillInLobbies();
    }
}
