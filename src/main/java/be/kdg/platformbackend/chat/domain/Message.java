package be.kdg.platformbackend.chat.domain;

import be.kdg.platformbackend.user.domain.UserId;

import java.time.LocalDateTime;

public record Message(
        MessageId messageId,
        ChatId friendshipId,
        String messageText,
        LocalDateTime sendTime,
        UserId sender,
        ChatType chatType
) {
    public static Message createMessage(String messageText, UserId sender, ChatId chatId, ChatType chatType) {
        return new Message(
                MessageId.random(),
                chatId,
                messageText,
                LocalDateTime.now(),
                sender,
                chatType
        );
    }

}
