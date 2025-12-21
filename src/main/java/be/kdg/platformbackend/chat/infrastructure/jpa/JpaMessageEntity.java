package be.kdg.platformbackend.chat.infrastructure.jpa;

import be.kdg.platformbackend.chat.domain.*;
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

    @Column(nullable = true)
    private UUID sender;

    @Enumerated(EnumType.STRING)
    private ChatType chatType;

    @Enumerated(EnumType.STRING)
    private MessageType messageType;

    protected JpaMessageEntity() {
    } // for JPA

    public JpaMessageEntity(UUID id, UUID chatId, String messageText, LocalDateTime sendTime, UUID sender, ChatType chatType, MessageType messageType) {
        this.id = id;
        this.chatId = chatId;
        this.messageText = messageText;
        this.sendTime = sendTime;
        this.sender = sender;
        this.chatType= chatType;
        this.messageType= messageType;
    }

    public static JpaMessageEntity fromDomain(Message message) {
        UUID senderId= null;
        if (message.sender()!=null) {
            senderId=message.sender().id();
        }
        return new JpaMessageEntity(
                message.messageId().id(),
                message.friendshipId().id(),
                message.messageText(),
                message.sendTime(),
                senderId,
                message.chatType(),
                message.messageType()
        );
    }

    public Message toDomain() {
        UserId senderId= null;
        if (sender!=null) {
            senderId=new UserId(sender);
        }
        return new Message(
                new MessageId(id),
                new ChatId(chatId),
                messageText,
                sendTime,
                senderId,
                chatType,
                messageType
        );
    }
}
