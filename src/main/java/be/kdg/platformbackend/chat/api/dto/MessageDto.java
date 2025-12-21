package be.kdg.platformbackend.chat.api.dto;

import be.kdg.platformbackend.chat.domain.Message;

import java.time.LocalDateTime;
import java.util.UUID;

public record MessageDto(
        UUID messageId,
        UUID chatId,
        String messageText,
        LocalDateTime sendTime,
        UUID sender,
        String chatType,
        String messageType
) {
    public static MessageDto fromDomain(Message message) {
        UUID senderId= null;
        if (message.sender()!=null) {
            senderId=message.sender().id();
        }
        return new MessageDto(
                message.messageId().id(),
                message.friendshipId().id(),
                message.messageText(),
                message.sendTime(),
                senderId,
                message.chatType().name(),
                message.messageType().name()
        );
    }
}
