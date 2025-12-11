package be.kdg.platformbackend.friends.application;

import be.kdg.platformbackend.friends.api.dto.FriendRequestDto;
import be.kdg.platformbackend.friends.api.dto.FriendshipDto;
import be.kdg.platformbackend.friends.domain.FriendRequest;
import be.kdg.platformbackend.friends.domain.FriendRequestRepository;
import be.kdg.platformbackend.friends.domain.Friendship;
import be.kdg.platformbackend.friends.domain.FriendshipRepository;
import be.kdg.platformbackend.friends.domain.id.FriendRequestId;
import be.kdg.platformbackend.friends.domain.id.FriendshipId;
import be.kdg.platformbackend.shared.application.NotificationService;
import be.kdg.platformbackend.shared.domain.FriendRequestAlreadyExistsException;
import be.kdg.platformbackend.shared.domain.NotFoundException;
import be.kdg.platformbackend.shared.domain.UnauthorizedRequestException;
import be.kdg.platformbackend.user.application.UserService;
import be.kdg.platformbackend.user.domain.UserId;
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
    private final UserService userService;
    private final NotificationService notificationService;

    public FriendshipService(FriendshipRepository friendshipRepository, FriendRequestRepository friendRequestRepository, UserService userService, NotificationService notificationService) {
        this.friendshipRepository = friendshipRepository;
        this.friendRequestRepository = friendRequestRepository;
        this.userService = userService;
        this.notificationService = notificationService;
    }

    public List<FriendshipDto> getFriendshipsFromUser(UserId userId) {
        var friendships = friendshipRepository.getFriendshipByUserId(userId.id());

        return friendships.stream()
                .map(f -> {
                    var userA = userService.findById(f.getUserA());
                    var userB = userService.findById(f.getUserB());

                    return FriendshipDto.from(f, userA, userB);
                })
                .toList();
    }

    public List<FriendRequestDto> getReceivedFriendRequests(UserId userId) {
        var requests = friendRequestRepository.getReceivedFriendRequestsByUserId(userId);

        return requests.stream()
                .map(friendRequest ->{
                    var sender = userService.findById(friendRequest.getSender());
                    var receiver = userService.findById(friendRequest.getReceiver());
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

        var sender = userService.findById(request.getSender());
        var receiver = userService.findById(request.getReceiver());

        friendRequestRepository.addRequest(request);

        notificationService.sendFriendRequest(sender, receiver);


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

            var sender = userService.findById(request.getSender());
            var receiver = userService.findById(request.getReceiver());

            notificationService.acceptedFriendship(sender, receiver);

            return FriendshipDto.from(friend, sender, receiver);
        } else {
            throw new UnauthorizedRequestException("User is not receiver of message.");
        }
    }

    public void cancelRequest(FriendRequestId friendRequestId, UserId userId) {
        var request = friendRequestRepository.findById(friendRequestId) .orElseThrow(() -> new NotFoundException("Request not found"));

        if(request.getReceiver().equals(userId)) {
            friendRequestRepository.deleteRequest(request.getId());
        } else {
            throw new UnauthorizedRequestException("User is not receiver of message.");
        }
    }


    public void stopFriendship(FriendshipId friendshipId, UserId userId) {
        var user = userService.findById(userId);

        var friendship = friendshipRepository.getFriendshipById(friendshipId).orElseThrow(() -> new NotFoundException("Friendship is Not Found"));

        if (!friendship.isParticipant(user.getId())) {
            throw new UnauthorizedRequestException("User is not part of this friendship");
        }

        friendshipRepository.deleteFriendship(friendship);
    }

    public boolean areFriends(UserId userId, UserId otherUserId) {
        return friendshipRepository.existsByUsers(userId, otherUserId);
    }
}
