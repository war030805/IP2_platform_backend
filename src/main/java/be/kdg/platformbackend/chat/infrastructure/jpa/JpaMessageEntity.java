package be.kdg.platformbackend.chat.infrastructure.jpa;

import be.kdg.platformbackend.chat.domain.Message;
import be.kdg.platformbackend.chat.domain.MessageId;
import be.kdg.platformbackend.friends.domain.id.FriendshipId;
import be.kdg.platformbackend.user.domain.UserId;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "messages")
public class JpaMessageEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private UUID friendshipId;

    @Column(nullable = false)
    private String messageText;

    @Column(nullable = false)
    private LocalDateTime sendTime;

    @Column(nullable = false)
    private UUID sender;

    protected JpaMessageEntity() {
    } // for JPA

    public JpaMessageEntity(UUID id, UUID friendshipId, String messageText, LocalDateTime sendTime, UUID sender) {
        this.id = id;
        this.friendshipId = friendshipId;
        this.messageText = messageText;
        this.sendTime = sendTime;
        this.sender = sender;
    }

    public static JpaMessageEntity fromDomain(Message message) {
        return new JpaMessageEntity(
                message.messageId().id(),
                message.friendshipId().id(),
                message.messageText(),
                message.sendTime(),
                message.sender().id()
        );
    }

    public Message toDomain() {
        return new Message(
                new MessageId(id),
                new FriendshipId(friendshipId),
                messageText,
                sendTime,
                new UserId(sender)
        );
    }
}
