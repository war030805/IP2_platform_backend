package be.kdg.platformbackend.chat.api.dto;

import be.kdg.platformbackend.chat.domain.ChatType;
import be.kdg.platformbackend.chat.domain.Message;

import java.time.LocalDateTime;
import java.util.UUID;

public record MessageDto(
        UUID messageId,
        UUID friendshipId,
        String messageText,
        LocalDateTime sendTime,
        UUID sender,
        ChatType chatType
) {
    public static MessageDto fromDomain(Message message) {
        return new MessageDto(
                message.messageId().id(),
                message.friendshipId().id(),
                message.messageText(),
                message.sendTime(),
                message.sender().id(),
                message.chatType()
        );
    }
}
