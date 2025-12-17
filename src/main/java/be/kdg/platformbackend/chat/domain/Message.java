package be.kdg.platformbackend.chat.domain;

import be.kdg.platformbackend.friends.domain.id.FriendshipId;
import be.kdg.platformbackend.user.domain.UserId;

import java.time.LocalDateTime;

public record Message(
        MessageId messageId,
        FriendshipId friendshipId,
        String messageText,
        LocalDateTime sendTime,
        UserId sender
) {
    public static Message createMessage(String messageText, UserId sender, FriendshipId friendshipId) {
        return new Message(
                MessageId.random(),
                friendshipId,
                messageText,
                LocalDateTime.now(),
                sender
        );
    }
}
