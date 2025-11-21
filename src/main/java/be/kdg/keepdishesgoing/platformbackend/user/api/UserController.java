package be.kdg.keepdishesgoing.platformbackend.user.api;

import be.kdg.keepdishesgoing.platformbackend.shared.domain.UnauthorizedAccessToUserProfile;
import be.kdg.keepdishesgoing.platformbackend.user.application.UserService;
import be.kdg.keepdishesgoing.platformbackend.user.domain.User;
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
    public void addUser(@RequestBody User user){
        userService.create(user);
    }

    @GetMapping("/{userId}")
    public User getUserByUserId(@PathVariable UUID userId){
        return userService.findById(userId);
    }

    @PutMapping
    @PreAuthorize("hasAuthority('user')")
    public void updateUser(@AuthenticationPrincipal Jwt token, @RequestBody User user){
            if(authenticateAccessingUser(token, user)) throw new UnauthorizedAccessToUserProfile("You do not have access to edit this user profile");
    }

    private boolean authenticateAccessingUser(Jwt token, User user){
        return user.getId().id() == UUID.fromString(token.getSubject());
    }
}
