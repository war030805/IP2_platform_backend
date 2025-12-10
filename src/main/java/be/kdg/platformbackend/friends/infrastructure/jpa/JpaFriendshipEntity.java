package be.kdg.platformbackend.friends.infrastructure.jpa;

import be.kdg.platformbackend.friends.domain.Friendship;
import be.kdg.platformbackend.friends.domain.id.FriendshipId;
import be.kdg.platformbackend.user.domain.UserId;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;


@Entity
@Table(
        name = "friendships",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"user_a_id", "user_b_id"})
        }
)
public class JpaFriendshipEntity {
    @Id
    private UUID id;
    @Column(name = "user_a_id", nullable = false)
    private UUID userAId;
    @Column(name = "user_b_id", nullable = false)
    private UUID userBId;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public JpaFriendshipEntity() {} //For JPA

    public JpaFriendshipEntity(UUID id, UUID userAId, UUID userBId, LocalDateTime createdAt) {
        this.id = id;
        this.userAId = userAId;
        this.userBId = userBId;
        this.createdAt = createdAt;
    }

    public static Friendship toDomain(JpaFriendshipEntity jpaFriendshipEntity) {
        return new Friendship(
            new FriendshipId(jpaFriendshipEntity.id),
            new UserId(jpaFriendshipEntity.userAId),
            new UserId(jpaFriendshipEntity.userBId),
            jpaFriendshipEntity.createdAt
        );
    }

    public static JpaFriendshipEntity fromDomain(Friendship friendship) {
        return new JpaFriendshipEntity(
                friendship.getId().id(),
                friendship.getUserA().id(),
                friendship.getUserB().id(),
                friendship.getCreatedAt()
        );
    }
}
