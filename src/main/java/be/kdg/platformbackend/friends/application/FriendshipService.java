package be.kdg.platformbackend.friends.application;

import be.kdg.platformbackend.friends.domain.Friendship;
import be.kdg.platformbackend.friends.domain.FriendshipRepository;
import be.kdg.platformbackend.shared.domain.NotFoundException;
import be.kdg.platformbackend.user.domain.UserId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class FriendshipService {
    private final FriendshipRepository friendshipRepository;

    public FriendshipService(FriendshipRepository friendshipRepository) {
        this.friendshipRepository = friendshipRepository;
    }

    public List<Friendship> getFriendshipFromUser(UserId userId) {
        var friendships = friendshipRepository.getFriendshipByUserId(userId.id());

        if (friendships.isEmpty()) {
            throw new NotFoundException("No friendship found for user " + userId.id());
        } else{
            return friendships ;
        }
    }
}
