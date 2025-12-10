package be.kdg.platformbackend.friends.infrastructure.jpa;

import be.kdg.platformbackend.friends.domain.FriendRequest;
import be.kdg.platformbackend.friends.domain.id.FriendRequestId;
import be.kdg.platformbackend.user.domain.UserId;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "friend_requests",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"sender", "receiver"})
        }
)
public class JpaFriendRequestEntity {
    @Id
    private UUID id;

    @Column(nullable = false)
    private UUID sender;

    @Column(nullable = false)
    private UUID receiver;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public JpaFriendRequestEntity() {} //For JPA

    public JpaFriendRequestEntity(UUID id, UUID sender, UUID receiver, LocalDateTime createdAt) {
        this.id = id;
        this.sender = sender;
        this.receiver = receiver;
        this.createdAt = createdAt;
    }

    public static FriendRequest toDomain(JpaFriendRequestEntity jpaFriendRequestEntity) {
        return new FriendRequest(
                new FriendRequestId(jpaFriendRequestEntity.id),
                new UserId(jpaFriendRequestEntity.sender),
                new UserId(jpaFriendRequestEntity.receiver),
                jpaFriendRequestEntity.createdAt
        );
    }

    public static JpaFriendRequestEntity fromDomain(FriendRequest request) {
        return new JpaFriendRequestEntity(
                request.getId().id(),
                request.getSender().id(),
                request.getReceiver().id(),
                request.getCreatedAt()
        );
    }
}
