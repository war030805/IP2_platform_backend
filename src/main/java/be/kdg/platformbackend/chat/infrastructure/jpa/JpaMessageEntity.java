package be.kdg.platformbackend.chat.infrastructure.jpa;

import be.kdg.platformbackend.chat.domain.ChatId;
import be.kdg.platformbackend.chat.domain.ChatType;
import be.kdg.platformbackend.chat.domain.Message;
import be.kdg.platformbackend.chat.domain.MessageId;
import be.kdg.platformbackend.user.domain.UserId;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "messages")
public class JpaMessageEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private UUID chatId;

    @Column(nullable = false)
    private String messageText;

    @Column(nullable = false)
    private LocalDateTime sendTime;

    @Column(nullable = false)
    private UUID sender;

    @Enumerated(EnumType.STRING)
    private ChatType chatType;

    protected JpaMessageEntity() {
    } // for JPA

    public JpaMessageEntity(UUID id, UUID chatId, String messageText, LocalDateTime sendTime, UUID sender, ChatType chatType) {
        this.id = id;
        this.chatId = chatId;
        this.messageText = messageText;
        this.sendTime = sendTime;
        this.sender = sender;
        this.chatType= chatType;
    }

    public static JpaMessageEntity fromDomain(Message message) {
        return new JpaMessageEntity(
                message.messageId().id(),
                message.friendshipId().id(),
                message.messageText(),
                message.sendTime(),
                message.sender().id(),
                message.chatType()
        );
    }

    public Message toDomain() {
        return new Message(
                new MessageId(id),
                new ChatId(chatId),
                messageText,
                sendTime,
                new UserId(sender),
                chatType
        );
    }
}
