package be.kdg.platformbackend.friends.domain;

import be.kdg.platformbackend.friends.domain.id.FriendshipId;
import be.kdg.platformbackend.shared.domain.UnauthorizedRequestException;
import be.kdg.platformbackend.user.domain.UserId;
import lombok.Getter;
import org.jmolecules.ddd.annotation.Entity;

import java.time.LocalDateTime;
import java.util.Objects;

@Getter
@Entity
public class Friendship {
    private final FriendshipId id;
    private final UserId userA;
    private final UserId userB;
    private final LocalDateTime createdAt;

    public Friendship(FriendshipId id,UserId userA, UserId userB, LocalDateTime createdAt) {
        this.id = id;
        if (userA.equals(userB)) {
            throw new UnauthorizedRequestException("A user cannot be friends with themselves.");
        }

        if (userA.toString().compareTo(userB.toString()) < 0) {
            this.userA = userA;
            this.userB = userB;
        } else {
            this.userA = userB;
            this.userB = userA;
        }

        this.createdAt = createdAt;
    }

    public boolean isParticipant(UserId userId) {
        return userA.equals(userId) || userB.equals(userId);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Friendship other)) return false;
        return Objects.equals(userA, other.userA) &&
                Objects.equals(userB, other.userB);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userA, userB);
    }

    public UserId getOtherFriendUserId(UserId userId) {
        if (userA.equals(userId)) {
            return userB;
        }
        return userA;
    }
}
