package be.kdg.platformbackend.user.api;

import be.kdg.platformbackend.shared.domain.UnauthorizedAccessToUserProfile;
import be.kdg.platformbackend.user.application.UserService;
import be.kdg.platformbackend.user.domain.User;
import be.kdg.platformbackend.user.domain.UserId;
import be.kdg.platformbackend.user.domain.status.UserStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<Void> addUser(@RequestBody UserDto user) {
        userService.create(user.toDomain());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{userId}")
    public ResponseEntity<User> getUserByUserId(@PathVariable UUID userId) {
        return ResponseEntity.ok(userService.findById(new UserId(userId)));
    }

    @PutMapping
    @PreAuthorize("hasAuthority('user')")
    public ResponseEntity<Void> updateUser(@AuthenticationPrincipal Jwt token, @RequestBody UserDto user) {
        if (authenticateAccessingUser(token, user))
            throw new UnauthorizedAccessToUserProfile("You do not have access to edit this user profile");
        return ResponseEntity.ok().build();
    }

    @GetMapping
    public ResponseEntity<List<UserDto>> getAllUsers() {
        var users = userService.findAllUsers();
        return ResponseEntity.ok(users.stream().map(UserDto::from).toList());
    }

    @PutMapping("/{status}")
    public ResponseEntity<Void> updateStatusUser(@AuthenticationPrincipal Jwt token,  @PathVariable UserStatus status) {
        var userId = new UserId(UUID.fromString(token.getSubject()));
        userService.setStatusFromUser(userId, status);
        return ResponseEntity.ok().build();
    }

    private boolean authenticateAccessingUser(Jwt token, UserDto user) {
        return user.id().id() == UUID.fromString(token.getSubject());
    }
}
