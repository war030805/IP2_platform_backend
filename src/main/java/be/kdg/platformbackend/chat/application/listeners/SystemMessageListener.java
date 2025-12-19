package be.kdg.platformbackend.chat.application.listeners;

import be.kdg.platformbackend.chat.application.ChatService;
import be.kdg.platformbackend.chat.domain.ChatException;
import be.kdg.platformbackend.chat.domain.MessageType;
import be.kdg.platformbackend.chat.domain.listener.SystemMessageMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
public class SystemMessageListener {

    public final ChatService chatService;


    public SystemMessageListener(ChatService chatService) {
        this.chatService = chatService;
    }

    @TransactionalEventListener
    public void onSystemMessage(SystemMessageMessage systemMessageMessage) {
        try {
            chatService.createMessage(systemMessageMessage.getMessage(),
                    null,
                    systemMessageMessage.getChatId(),
                    systemMessageMessage.getChatType(),
                    MessageType.SYSTEM
            );
        } catch (ChatException chatException) {
            log.error(chatException.getMessage(), chatException);
        }
    }
}
