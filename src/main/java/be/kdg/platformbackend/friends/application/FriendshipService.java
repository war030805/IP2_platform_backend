package be.kdg.platformbackend.friends.application;

import be.kdg.platformbackend.friends.api.dto.FriendRequestDto;
import be.kdg.platformbackend.friends.api.dto.FriendshipDto;
import be.kdg.platformbackend.friends.domain.FriendRequest;
import be.kdg.platformbackend.friends.domain.FriendRequestRepository;
import be.kdg.platformbackend.friends.domain.Friendship;
import be.kdg.platformbackend.friends.domain.FriendshipRepository;
import be.kdg.platformbackend.friends.domain.id.FriendRequestId;
import be.kdg.platformbackend.friends.domain.id.FriendshipId;
import be.kdg.platformbackend.shared.domain.FriendRequestAlreadyExistsException;
import be.kdg.platformbackend.shared.domain.NotFoundException;
import be.kdg.platformbackend.user.domain.UserId;
import be.kdg.platformbackend.user.domain.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class FriendshipService {
    private final FriendshipRepository friendshipRepository;
    private final FriendRequestRepository friendRequestRepository;
    private final UserRepository userRepository;

    public FriendshipService(FriendshipRepository friendshipRepository, FriendRequestRepository friendRequestRepository, UserRepository userRepository) {
        this.friendshipRepository = friendshipRepository;
        this.friendRequestRepository = friendRequestRepository;
        this.userRepository = userRepository;
    }

    public List<FriendshipDto> getFriendshipFromUser(UserId userId) {
        var friendships = friendshipRepository.getFriendshipByUserId(userId.id());

        return friendships.stream()
                .map(f -> {
                    var userA = userRepository.findById(f.getUserA().id())
                            .orElseThrow(() -> new NotFoundException("User not found"));
                    var userB = userRepository.findById(f.getUserB().id())
                            .orElseThrow(() -> new NotFoundException("User not found"));

                    return FriendshipDto.from(f, userA, userB);
                })
                .toList();
    }

    public List<FriendRequestDto> getReceivedFriendRequests(UserId userId) {
        var requests = friendRequestRepository.getReceivedFriendRequestsByUserId(userId);

        return requests.stream()
                .map(friendRequest ->{
                    var sender = userRepository.findById(friendRequest.getSender().id())
                            .orElseThrow(() -> new NotFoundException("User not found"));
                    var receiver = userRepository.findById(friendRequest.getReceiver().id())
                            .orElseThrow(() -> new NotFoundException("User not found"));

                    var mutualFriends = calculateMutualFriends(sender.getId(), receiver.getId());
                    return FriendRequestDto.from(friendRequest, sender, receiver, mutualFriends);
                })
                .toList();
    }

    public FriendRequestDto sendFriendRequest(UserId senderUserId, UserId receiverUserId) {
        boolean exists = friendRequestRepository.existsBySenderAndReceiver(senderUserId,receiverUserId);
        if (exists) {
            throw new FriendRequestAlreadyExistsException("Friend request already sent");
        }

        var request = new FriendRequest(new FriendRequestId(UUID.randomUUID()), senderUserId, receiverUserId, LocalDateTime.now());

        var sender = userRepository.findById(request.getSender().id())
                .orElseThrow(() -> new NotFoundException("User not found"));
        var receiver = userRepository.findById(request.getReceiver().id())
                .orElseThrow(() -> new NotFoundException("User not found"));

        friendRequestRepository.addRequest(request);

        //todo: notification

        return FriendRequestDto.from(request, sender, receiver, calculateMutualFriends(senderUserId, receiverUserId));
    }

    private int calculateMutualFriends(UserId user1, UserId user2) {
        var friendsOfUser1 = friendshipRepository.getFriendshipByUserId(user1.id());
        var friendsOfUser2 = friendshipRepository.getFriendshipByUserId(user2.id());

        var friendIds1 = friendsOfUser1.stream()
                .map(f -> f.getUserA().equals(user1) ? f.getUserB() : f.getUserA())
                .collect(Collectors.toSet());

        var friendIds2 = friendsOfUser2.stream()
                .map(f -> f.getUserA().equals(user2) ? f.getUserB() : f.getUserA())
                .collect(Collectors.toSet());

        friendIds1.retainAll(friendIds2);
        return friendIds1.size();
    }

    public FriendshipDto acceptRequest(FriendRequestId friendRequestId, UserId userId) {
        var request = friendRequestRepository.findById(friendRequestId) .orElseThrow(() -> new NotFoundException("Request not found"));

        if(request.getReceiver().equals(userId)) {
            friendRequestRepository.deleteRequest(request.getId());
            var friend = new Friendship(new FriendshipId(UUID.randomUUID()), new UserId(request.getReceiver().id()), new UserId(request.getSender().id()), LocalDateTime.now());
            friendshipRepository.addFriendship(friend);

            var sender = userRepository.findById(request.getSender().id())
                    .orElseThrow(() -> new NotFoundException("User not found"));
            var receiver = userRepository.findById(request.getReceiver().id())
                    .orElseThrow(() -> new NotFoundException("User not found"));

            //todo: notificatie naar sender en receiver.

            return FriendshipDto.from(friend, sender, receiver);
        } else {
            //todo: throw juiste exception
            throw new NotFoundException("User is not receiver of message.");
        }
    }

    public void cancelRequest(FriendRequestId friendRequestId, UserId userId) {
        var request = friendRequestRepository.findById(friendRequestId) .orElseThrow(() -> new NotFoundException("Request not found"));

        if(request.getReceiver().equals(userId)) {
            friendRequestRepository.deleteRequest(request.getId());
        } else {
            //todo: throw juiste exception
            throw new NotFoundException("User is not receiver of message.");
        }
    }


}
