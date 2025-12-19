package be.kdg.platformbackend.chat.application.eventListeners;

import be.kdg.platformbackend.chat.application.ChatService;
import be.kdg.platformbackend.lobby.application.events.LobbyRemovedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

import static org.springframework.transaction.event.TransactionPhase.BEFORE_COMMIT;

@Slf4j
@Component
public class ChatEventListener {
    private final ChatService chatService;


    public ChatEventListener(ChatService chatService) {
        this.chatService = chatService;
    }


    @TransactionalEventListener(phase = BEFORE_COMMIT)
    public void onLobbyRemoved(LobbyRemovedEvent lobbyRemovedEvent) {
        try {
            chatService.removeMessages(lobbyRemovedEvent.getLobbyId());
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw e;
        }
    }
}
