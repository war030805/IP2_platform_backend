package be.kdg.platformbackend.friends.application;

import be.kdg.platformbackend.friends.api.dto.FriendshipDto;
import be.kdg.platformbackend.friends.domain.Friendship;
import be.kdg.platformbackend.friends.domain.FriendshipRepository;
import be.kdg.platformbackend.shared.domain.NotFoundException;
import be.kdg.platformbackend.user.domain.UserId;
import be.kdg.platformbackend.user.domain.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class FriendshipService {
    private final FriendshipRepository friendshipRepository;
    private final UserRepository userRepository;

    public FriendshipService(FriendshipRepository friendshipRepository, UserRepository userRepository) {
        this.friendshipRepository = friendshipRepository;
        this.userRepository = userRepository;
    }

    public List<FriendshipDto> getFriendshipFromUser(UserId userId) {
        var friendships = friendshipRepository.getFriendshipByUserId(userId.id());

        return friendships.stream()
                .map(f -> {
                    var userA = userRepository.findById(f.getUserA().id())
                            .orElseThrow();
                    var userB = userRepository.findById(f.getUserB().id())
                            .orElseThrow();

                    return FriendshipDto.from(f, userA, userB);
                })
                .toList();
    }
}
