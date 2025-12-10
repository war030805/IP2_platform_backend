package be.kdg.platformbackend.friends.api;

import be.kdg.platformbackend.friends.api.dto.FriendRequestDto;
import be.kdg.platformbackend.friends.api.dto.FriendshipDto;
import be.kdg.platformbackend.friends.application.FriendshipService;
import be.kdg.platformbackend.friends.domain.id.FriendRequestId;
import be.kdg.platformbackend.friends.domain.id.FriendshipId;
import be.kdg.platformbackend.user.domain.UserId;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/friendship")
public class FriendshipController {
    private final FriendshipService friendshipService;

    public FriendshipController(FriendshipService friendshipService) {
        this.friendshipService = friendshipService;
    }

    @GetMapping
    public ResponseEntity<List<FriendshipDto>> getFriendships(@AuthenticationPrincipal Jwt token) {
        var userId = new UserId(UUID.fromString(token.getSubject()));
        return ResponseEntity.ok(friendshipService.getFriendshipsFromUser(userId));
    }

    @GetMapping("/receivedRequests")
    public ResponseEntity<List<FriendRequestDto>> getReceivedFriendRequests(@AuthenticationPrincipal Jwt token) {
        var userId = new UserId(UUID.fromString(token.getSubject()));
        return ResponseEntity.ok(friendshipService.getReceivedFriendRequests(userId));
    }

    @PostMapping("/sendFriendRequest/{receiverUserId}")
    public ResponseEntity<FriendRequestDto> sendFriendRequest(@AuthenticationPrincipal Jwt token,@PathVariable("receiverUserId") UUID receiverUserId) {
        var senderUserId = new UserId(UUID.fromString(token.getSubject()));
        var request = friendshipService.sendFriendRequest(senderUserId, new UserId(receiverUserId));

        return ResponseEntity.ok(request);
    }

    @PostMapping("/acceptRequest/{friendRequestId}")
    public ResponseEntity<FriendshipDto> acceptFriendRequest(@AuthenticationPrincipal Jwt token,@PathVariable("friendRequestId") UUID friendRequestId) {
        var userId = new UserId(UUID.fromString(token.getSubject()));
        var friendship=friendshipService.acceptRequest(new FriendRequestId(friendRequestId), userId);
        return ResponseEntity.ok(friendship);
    }

    @DeleteMapping("/deleteRequest/{friendRequestId}")
    public ResponseEntity<Void> deleteFriendRequest(@AuthenticationPrincipal Jwt token,@PathVariable("friendRequestId") UUID friendRequestId) {
        var userId = new UserId(UUID.fromString(token.getSubject()));
        friendshipService.cancelRequest(new FriendRequestId(friendRequestId), userId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/stopFriendship/{friendshipId}")
    public ResponseEntity<Void> stopFriendship(@AuthenticationPrincipal Jwt token,@PathVariable("friendshipId") UUID friendshipId) {
        var userId = new UserId(UUID.fromString(token.getSubject()));
        friendshipService.stopFriendship(new FriendshipId(friendshipId), userId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/isFriend/{otherUserId}")
    public ResponseEntity<Boolean> isFriend(@AuthenticationPrincipal Jwt token,@PathVariable("otherUserId") UUID otherUserId) {
        var userId = new UserId(UUID.fromString(token.getSubject()));
        boolean areFriends = friendshipService.areFriends(userId, new UserId(otherUserId));
        return ResponseEntity.ok(areFriends);
    }
}
