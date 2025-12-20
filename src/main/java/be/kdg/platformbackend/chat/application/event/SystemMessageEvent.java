package be.kdg.platformbackend.chat.application.event;

import be.kdg.platformbackend.chat.domain.ChatId;
import be.kdg.platformbackend.chat.domain.ChatType;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class SystemMessageEvent extends ApplicationEvent {
    private final String message;
    private final ChatId chatId;
    private final ChatType chatType;
    public SystemMessageEvent(Object source, String message, ChatId chatId, ChatType chatType) {
        super(source);
        this.message = message;
        this.chatId = chatId;
        this.chatType = chatType;
    }
}
