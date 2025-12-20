package be.kdg.platformbackend.chat.domain;

import be.kdg.platformbackend.user.domain.UserId;

import java.time.LocalDateTime;

public record Message(
        MessageId messageId,
        ChatId friendshipId,
        String messageText,
        LocalDateTime sendTime,
        UserId sender,
        ChatType chatType,
        MessageType messageType
) {
    public Message {
        if (sender == null && messageType.equals(MessageType.PERSON)) {
            throw new ChatException("sender is required for NORMAL messages");
        }
    }

    public static Message createMessage(String messageText, UserId sender, ChatId chatId, ChatType chatType, MessageType messageType) {
        return new Message(
                MessageId.random(),
                chatId,
                messageText,
                LocalDateTime.now(),
                sender,
                chatType,
                messageType
        );
    }

}
