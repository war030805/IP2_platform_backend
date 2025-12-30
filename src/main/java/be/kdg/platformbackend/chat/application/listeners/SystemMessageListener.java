package be.kdg.platformbackend.chat.application.listeners;

import be.kdg.platformbackend.chat.application.ChatService;
import be.kdg.platformbackend.chat.application.event.SystemMessageEvent;
import be.kdg.platformbackend.chat.domain.ChatException;
import be.kdg.platformbackend.chat.domain.MessageType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

import static org.springframework.transaction.event.TransactionPhase.BEFORE_COMMIT;

@Slf4j
@Component
public class SystemMessageListener {

    public final ChatService chatService;


    public SystemMessageListener(ChatService chatService) {
        this.chatService = chatService;
    }

    @TransactionalEventListener(phase = BEFORE_COMMIT)
    public void onSystemMessage(SystemMessageEvent systemMessageEvent) {
        try {
            chatService.createMessage(systemMessageEvent.getMessage(),
                    null,
                    systemMessageEvent.getChatId(),
                    systemMessageEvent.getChatType(),
                    MessageType.SYSTEM
            );
        } catch (ChatException chatException) {
            log.error(chatException.getMessage(), chatException);
            throw chatException;
        }
    }
}
