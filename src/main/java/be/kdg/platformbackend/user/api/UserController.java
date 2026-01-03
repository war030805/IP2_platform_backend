package be.kdg.platformbackend.user.api;

import be.kdg.platformbackend.shared.domain.UnauthorizedAccessToUserProfile;
import be.kdg.platformbackend.shop.application.GamesService;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.user.api.dto.*;
import be.kdg.platformbackend.user.application.UserAchievementService;
import be.kdg.platformbackend.user.application.UserService;
import be.kdg.platformbackend.user.domain.User;
import be.kdg.platformbackend.user.domain.UserId;
import be.kdg.platformbackend.user.domain.status.UserStatus;
import be.kdg.platformbackend.user.domain.userAchievent.UserAchievement;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;
    private final UserAchievementService userAchievementService;
    private final GamesService gamesService;

    public UserController(UserService userService, UserAchievementService userAchievementService, GamesService gamesService) {
        this.userService = userService;
        this.userAchievementService = userAchievementService;
        this.gamesService = gamesService;
    }

    @PostMapping
    public ResponseEntity<Void> addUser(@RequestBody UserDto user, @AuthenticationPrincipal Jwt token) {
        userService.create(user.toDomain());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{userId}")
    public ResponseEntity<UserDto> getUserByUserId(@PathVariable UUID userId, @AuthenticationPrincipal Jwt token) {
        return ResponseEntity.ok(
                UserDto.from(userService.findById(new UserId(userId), UserId.fromToken(token)))
        );
    }

    @PutMapping
    public ResponseEntity<Void> updateUser(@AuthenticationPrincipal Jwt token, @RequestBody UserDto user) {
        if (authenticateAccessingUser(token, user))
            throw new UnauthorizedAccessToUserProfile("You do not have access to edit this user profile");

        userService.update(user.toDomain());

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

    @GetMapping("/favorites")
    public ResponseEntity<List<UserFavoriteDto>> getAllUserFavorites(@AuthenticationPrincipal Jwt token) {
        var userId= UserId.fromToken(token);
        User user= userService.findById(userId, userId);

        Set<GameId> gamesIds=user.getFavouriteGames();


        return ResponseEntity.ok(gamesIds.stream()
                .map(gameId -> UserFavoriteDto.fromDomain(gameId, userId))
                .toList()
        );
    }

    @PostMapping("/{gameId}/favorites")
    public void addUserFavorite(@AuthenticationPrincipal Jwt token, @PathVariable UUID gameId) {
        var gameIdo=new GameId(gameId);
        gamesService.findGameByIdOptional(gameIdo)
                        .orElseThrow(gameIdo::notFound);
        userService.addFavoriteGame(UserId.createFromToken(token), gameIdo);

    }

    @DeleteMapping("/{gameId}/favorites")
    public void unFavoriteGame(@AuthenticationPrincipal Jwt token, @PathVariable UUID gameId) {
        userService.unFavoriteGame(UserId.createFromToken(token), new GameId(gameId));
    }

    @PatchMapping("/{userId}/visibility")
    public void updateProfileVisibility(@AuthenticationPrincipal Jwt token, @PathVariable UUID userId, @RequestBody ProfileVisibilityDto visibilityDto) {
        var accessingUserId = UserId.fromToken(token);
        if (!accessingUserId.id().equals(userId)) {
            throw new UnauthorizedAccessToUserProfile("You do not have access to edit this user profile");
        }
        userService.updateProfileVisibilitySettings(new UserId(userId), visibilityDto.statistics(), visibilityDto.achievements(), visibilityDto.progress());
    }

    @GetMapping("/{gameId}/userAchievements")
    public ResponseEntity<List<UserAchievementDto>> getUserAchievementsFromGame(@PathVariable UUID gameId, @AuthenticationPrincipal Jwt token) {
        var userId = UserId.fromToken(token);

        List<UserAchievement> userAchievements = userAchievementService.getAllUserAchievementsByGameAndUser(gameId, userId);


        List<UserAchievementDto> dtos = userAchievements.stream()
                .map(UserAchievementDto::fromDomain)
                .toList();
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{asked}/allUserAchievements")
    public ResponseEntity<List<UserAchievementDto>> getUserAchievementsWithAsker(@AuthenticationPrincipal Jwt token,
                                                                                 @PathVariable UUID asked) {
        var asker = UserId.fromToken(token);

        List<UserAchievement> userAchievements = userAchievementService.getAllUserAchievementsByUserWithAsker(asker, new UserId(asked));

        List<UserAchievementDto> dtos = userAchievements.stream()
                .map(UserAchievementDto::fromDomain)
                .toList();
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/notifications")
    public ResponseEntity<List<NotificationDto>> getNotifications(@AuthenticationPrincipal Jwt token) {
        var userId = UserId.fromToken(token);

        var notifications = userService.findAllNotificationsByUserId(userId);

        return ResponseEntity.ok(notifications.stream().map(NotificationDto::from).toList());
    }

    @PutMapping("/notifications/readAll")
    public ResponseEntity<Void>  readAllNotifications(@AuthenticationPrincipal Jwt token) {
        var userId = UserId.fromToken(token);
        userService.readAllNotificationsfromUser(userId);

        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/notifications/deleteAll")
    public ResponseEntity<Void>  deleteAllNotifications(@AuthenticationPrincipal Jwt token) {
        var userId = UserId.fromToken(token);
        userService.deleteAllNotifications(userId);

        return ResponseEntity.ok().build();
    }
}
