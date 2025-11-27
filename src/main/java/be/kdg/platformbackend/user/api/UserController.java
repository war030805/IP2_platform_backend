package be.kdg.platformbackend.user.api;

import be.kdg.platformbackend.shared.domain.UnauthorizedAccessToUserProfile;
import be.kdg.platformbackend.user.application.UserService;
import be.kdg.platformbackend.user.domain.User;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<Void> addUser(@RequestBody User user) {
        userService.create(user);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{userId}")
    public ResponseEntity<User> getUserByUserId(@PathVariable UUID userId) {
        return ResponseEntity.ok(userService.findById(userId)); //hier zit userAchievements bij dus dat kan gebruikt worden
    }

    @PutMapping
    @PreAuthorize("hasAuthority('user')")
    public ResponseEntity<Void> updateUser(@AuthenticationPrincipal Jwt token, @RequestBody User user) {
        if (authenticateAccessingUser(token, user))
            throw new UnauthorizedAccessToUserProfile("You do not have access to edit this user profile");
        return ResponseEntity.ok().build();
    }

    private boolean authenticateAccessingUser(Jwt token, User user) {
        return user.getId().id() == UUID.fromString(token.getSubject());
    }
}
