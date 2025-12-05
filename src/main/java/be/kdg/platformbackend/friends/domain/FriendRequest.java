package be.kdg.platformbackend.friends.domain;

import be.kdg.platformbackend.friends.domain.id.FriendRequestId;
import be.kdg.platformbackend.shared.domain.DuplicateValuesException;
import be.kdg.platformbackend.shared.domain.UnauthorizedRequestException;
import be.kdg.platformbackend.user.domain.User;
import be.kdg.platformbackend.user.domain.UserId;
import lombok.Getter;
import org.jmolecules.ddd.annotation.Entity;

import java.time.LocalDateTime;
import java.util.Objects;

@Getter
@Entity
public class FriendRequest {
    private final FriendRequestId id;
    private final UserId sender;
    private final UserId receiver;
    private final LocalDateTime createdAt;

    public FriendRequest(FriendRequestId id, UserId sender, UserId receiver, LocalDateTime createdAt) {
        this.id = id;
        if (sender.equals(receiver)) {
            throw new UnauthorizedRequestException("A user cannot send a friend request to themselves.");
        }
        this.sender = sender;
        this.receiver = receiver;
        this.createdAt = createdAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof FriendRequest other)) return false;
        return Objects.equals(sender, other.sender) &&
                Objects.equals(receiver, other.receiver);
    }

    @Override
    public int hashCode() {
        return Objects.hash(sender, receiver);
    }
}