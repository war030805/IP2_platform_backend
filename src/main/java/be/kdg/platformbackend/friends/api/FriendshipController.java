package be.kdg.platformbackend.friends.api;

import be.kdg.platformbackend.friends.api.dto.FriendshipDto;
import be.kdg.platformbackend.friends.application.FriendshipService;
import be.kdg.platformbackend.user.domain.UserId;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
        var friendships = friendshipService.getFriendshipFromUser(new UserId(UUID.fromString(token.getSubject())));

        var friendshipDtos = friendships.stream()
                .map(FriendshipDto::from)
                .toList();
        return ResponseEntity.ok(friendshipDtos);
    }
}
