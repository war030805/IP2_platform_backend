package be.kdg.platformbackend.friends.application;

import be.kdg.platformbackend.analytics.domain.socialAnalytics.FriendRequestStatus;
import be.kdg.platformbackend.analytics.domain.socialAnalytics.SocialAnalyticType;
import be.kdg.platformbackend.friends.api.dto.FriendRequestDto;
import be.kdg.platformbackend.friends.api.dto.FriendshipDto;
import be.kdg.platformbackend.friends.domain.FriendRequest;
import be.kdg.platformbackend.friends.domain.FriendRequestRepository;
import be.kdg.platformbackend.friends.domain.Friendship;
import be.kdg.platformbackend.friends.domain.FriendshipRepository;
import be.kdg.platformbackend.friends.domain.id.FriendRequestId;
import be.kdg.platformbackend.friends.domain.id.FriendshipId;
import be.kdg.platformbackend.shared.application.FacadeFindByIdOptionalUserService;
import be.kdg.platformbackend.shared.application.FacadeFriendRequestAnalyticsService;
import be.kdg.platformbackend.shared.application.FacadeFriendshipService;
import be.kdg.platformbackend.notification.application.NotificationService;
import be.kdg.platformbackend.shared.domain.FriendRequestAlreadyExistsException;
import be.kdg.platformbackend.shared.domain.NotFoundException;
import be.kdg.platformbackend.shared.domain.UnauthorizedRequestException;
import be.kdg.platformbackend.user.domain.UserId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class FriendshipService implements FacadeFriendshipService {
    private final FriendshipRepository friendshipRepository;
    private final FriendRequestRepository friendRequestRepository;
    private final FacadeFindByIdOptionalUserService findByIdOptionalUserService;
    private final NotificationService notificationService;
    private final FacadeFriendRequestAnalyticsService facadeFriendRequestAnalyticsService;

    public FriendshipService(FriendshipRepository friendshipRepository, FriendRequestRepository friendRequestRepository, FacadeFindByIdOptionalUserService findByIdOptionalUserService, NotificationService notificationService, FacadeFriendRequestAnalyticsService facadeFriendRequestAnalyticsService) {
        this.friendshipRepository = friendshipRepository;
        this.friendRequestRepository = friendRequestRepository;
        this.findByIdOptionalUserService = findByIdOptionalUserService;
        this.notificationService = notificationService;
        this.facadeFriendRequestAnalyticsService = facadeFriendRequestAnalyticsService;
    }

    public List<FriendshipDto> getFriendshipsFromUser(UserId userId) {
        var friendships = friendshipRepository.getFriendshipByUserId(userId.id());

        return friendships.stream()
                .map(f -> {
                    var userAId= f.getUserA();
                    var userA = findByIdOptionalUserService.findByIdOptional(userAId)
                            .orElseThrow(userAId::notFound);

                    var userBId= f.getUserB();
                    var userB = findByIdOptionalUserService.findByIdOptional(userBId)
                            .orElseThrow(userBId::notFound);

                    return FriendshipDto.from(f, userA, userB);
                })
                .toList();
    }

    public List<FriendRequestDto> getReceivedFriendRequests(UserId userId) {
        var requests = friendRequestRepository.getReceivedFriendRequestsByUserId(userId);

        return requests.stream()
                .map(friendRequest ->{
                    var senderId= friendRequest.getSender();
                    var sender = findByIdOptionalUserService.findByIdOptional(senderId)
                            .orElseThrow(senderId::notFound);

                    var receiverId = friendRequest.getReceiver();
                    var receiver = findByIdOptionalUserService.findByIdOptional(receiverId)
                            .orElseThrow(receiverId::notFound);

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



        var sender = findByIdOptionalUserService.findByIdOptional(senderUserId)
                .orElseThrow(senderUserId::notFound);

        var receiver = findByIdOptionalUserService.findByIdOptional(receiverUserId)
                .orElseThrow(receiverUserId::notFound);

        friendRequestRepository.addRequest(request);

        notificationService.sendFriendRequest(sender, receiver);

        findByIdOptionalUserService.saveUserWithNotifications(receiver);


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

            var senderId= request.getSender();
            var sender = findByIdOptionalUserService.findByIdOptional(senderId)
                    .orElseThrow(senderId::notFound);

            var receiverId = request.getReceiver();
            var receiver = findByIdOptionalUserService.findByIdOptional(receiverId)
                    .orElseThrow(receiverId::notFound);

            notificationService.acceptedFriendship(sender, receiver);


            findByIdOptionalUserService.saveUserWithNotifications(sender);

            facadeFriendRequestAnalyticsService.sendFriendRequestStatsToAnalyticsPlatform(friendRequestId.toString(),LocalDateTime.now(), FriendRequestStatus.ACCEPTED, SocialAnalyticType.FRIEND_REQUEST);
            return FriendshipDto.from(friend, sender, receiver);
        } else {
            throw new UnauthorizedRequestException("User is not receiver of message.");
        }
    }

    public void cancelRequest(FriendRequestId friendRequestId, UserId userId) {
        var request = friendRequestRepository.findById(friendRequestId) .orElseThrow(() -> new NotFoundException("Request not found"));

        if(request.getReceiver().equals(userId)) {
            friendRequestRepository.deleteRequest(request.getId());
            facadeFriendRequestAnalyticsService.sendFriendRequestStatsToAnalyticsPlatform(friendRequestId.toString(),LocalDateTime.now(), FriendRequestStatus.REJECTED, SocialAnalyticType.FRIEND_REQUEST);
        } else {
            throw new UnauthorizedRequestException("User is not receiver of message.");
        }
    }


    public void stopFriendship(FriendshipId friendshipId, UserId userId) {
        var user = findByIdOptionalUserService.findByIdOptional(userId)
                .orElseThrow(userId::notFound);

        var friendship = friendshipRepository.getFriendshipById(friendshipId).orElseThrow(() -> new NotFoundException("Friendship is Not Found"));

        if (!friendship.isParticipant(user.getId())) {
            throw new UnauthorizedRequestException("User is not part of this friendship");
        }

        friendshipRepository.deleteFriendship(friendship);
    }

    @Override
    public boolean areFriends(UserId userId, UserId otherUserId) {
        return friendshipRepository.existsByUsers(userId, otherUserId);
    }


    @Override
    public Optional<Boolean> areFriendsOptional(FriendshipId friendshipId, UserId posMember) {
        return friendshipRepository.getFriendshipById(friendshipId)
                .map(f -> f.isParticipant(posMember));
    }

    @Override
    public Optional<Friendship> findByIdOptional(FriendshipId friendshipId) {
        return friendshipRepository.getFriendshipById(friendshipId);
    }

    @Override
    public List<Friendship> getAllFriendShipsOfUser(UserId userId) {
        return friendshipRepository.getFriendshipByUserId(userId.id());
    }
}
