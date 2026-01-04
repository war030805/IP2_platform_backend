package be.kdg.platformbackend.user.application;

import be.kdg.platformbackend.notification.domain.Notification;
import be.kdg.platformbackend.library.domain.OwnedGame;
import be.kdg.platformbackend.shared.api.dto.AchievementAcquiredDto;
import be.kdg.platformbackend.shared.application.FacadeFriendshipService;
import be.kdg.platformbackend.shared.application.FacadeGamesService;
import be.kdg.platformbackend.shared.application.FacadeUserService;
import be.kdg.platformbackend.shared.domain.NotFoundException;
import be.kdg.platformbackend.shop.domain.game.Achievement;
import be.kdg.platformbackend.shop.domain.game.Game;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.user.domain.ProfileVisibility;
import be.kdg.platformbackend.user.domain.User;
import be.kdg.platformbackend.user.domain.UserId;
import be.kdg.platformbackend.user.domain.UserRepository;
import be.kdg.platformbackend.user.domain.status.UserStatus;
import be.kdg.platformbackend.user.domain.userAchievent.UserAchievement;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@Transactional
public class UserService implements FacadeUserService {
    private final UserRepository users;
    private final FacadeFriendshipService friendshipService;
    private final FacadeGamesService gamesService;

    public UserService(UserRepository users, FacadeFriendshipService friendshipService, FacadeGamesService gamesService) {
        this.users = users;
        this.friendshipService = friendshipService;
        this.gamesService = gamesService;
    }

    public void create(User user){
        this.users.create(user);
    }

    public User findById(UserId asked, UserId asker) {
        var user= this.users.findById(asked)
                .orElseThrow(asked::notFound);

        if (asker.equals(asked) || friendshipService.areFriends(asker, asked)) {
            return user;
        }

        return user.createUserToSendWhenAreNotFriends();
    }


    public User findById(UserId userId) {
        return this.users.findById(userId)
                .orElseThrow(userId::notFound);
    }

    private Optional<User> findByIdOptional(UserId userId) {
        return users.findById(userId);
    }

    public void update(User user){
        this.users.update(user);
    }

    @Override
    public void addOwnedGames(UserId id, List<GameId> gameIds) {
        findByIdOptional(id)
                .map(u -> {
                    u.addOwnedGames(gameIds);
                    addAchievementsToUser(u, gameIds);
                    users.save(u);
                    return u;
                });
    }

    private void addAchievementsToUser(User user, List<GameId> gameIds){
        gameIds.forEach(gameId -> {
            Game game = gamesService.findGameByIdOptional(gameId)
                    .orElseThrow(gameId::notFound);

            game.getAchievements().forEach(achievement -> {
                user.addAchievement(new UserAchievement(achievement.getId()));
            });
        });
    }

    @Override
    public void updateOwnedGame(UserId userId, GameId gameId, int hoursPlayed) {
        User user = users.findById(userId)
                .orElseThrow(userId::notFound);

        user.updateOwnedGame(gameId, hoursPlayed);
        users.save(user);
    }


    public void save(User user) {
        users.save(user);
    }

    public void addFavoriteGame(UserId userId, GameId gameId) {
        User user = users.findById(userId)
                .orElseThrow(userId::notFound);

        user.addFavoriteGame(gameId);
        users.save(user);
    }

    public void unFavoriteGame(UserId userId, GameId gameId) {
        var user = users.findById(userId)
                .orElseThrow(userId::notFound);

        user.unFavoriteGame(gameId);
        users.save(user);
    }

    public void updateProfileVisibilitySettings(UserId userId, ProfileVisibility statistics, ProfileVisibility achievements, ProfileVisibility progress) {
        User user = users.findById(userId)
                .orElseThrow(userId::notFound);

        user.updateProfileVisibilitySettings(statistics, achievements, progress);
        users.save(user);
    }

    public List<User> findAllUsers() {
        return this.users.findAll();
    }

    public void setStatusFromUser(UserId userId, UserStatus status) {
        var user = findById(userId);

        if(status==UserStatus.ONLINE){
            user.heartbeat();
        } else if(status==UserStatus.OFFLINE) {
            user.setOffline();
        } else {
            throw new NotFoundException("Status is Not FOUND");
        }

        users.save(user);
    }

    @Scheduled(fixedRate = 30000)
    public void checkOfflineUsers() {
        LocalDateTime threshold = LocalDateTime.now().minusMinutes(5);
        List<User> usersToOffline = users.findAllByLastSeenBefore(threshold);

        for (User user : usersToOffline) {
            user.setOffline();
            users.save(user);
        }
    }



    public void processAcquiredAchievement(AchievementAcquiredDto dto, Achievement achievement) {
        User user = users.findById(new UserId(dto.playerId()))
                .orElseThrow(() -> new NotFoundException("User not found: " + dto.playerId()));

        UserAchievement ua = user.getUserAchievements().stream()
                .filter(a -> a.getAchievementId().equals(achievement.getId()))
                .findFirst()
                .orElseGet(() -> {
                    UserAchievement created = new UserAchievement(achievement.getId(), 0, dto.unlockedAt());
                    user.getUserAchievements().add(created);
                    return created;
                });

        ua.markAsAcquired(achievement.getMaxProgress(), dto.unlockedAt());
        user.addTotalPoints(achievement.getPoints());
        users.save(user);
    }

    @Override
    public void subtractPoints(UserId userId, int points) {
        var user = users.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (user.getTotalPoints() < points) {
            throw new IllegalStateException("Not enough points");
        }

        user.subtractPoints(points);
        users.save(user);
    }

    @Override
    public List<GameId> getOwnedGamesForUser(UserId userId) {
        var user = users.findById(userId)
                .orElseThrow(userId::notFound);

        return user.getOwnedGames().stream()
                .map(OwnedGame::getGameId)
                .toList();
    }

    @Override
    public List<User> findUsersByIds(Set<UserId> members) {
        if (members == null || members.isEmpty()) {
            return List.of();
        }

        return users.findUsersById(members.stream().toList());
    }

    public List<Notification> findAllNotificationsByUserId(UserId userId) {
        var user = users.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        return users.findAllNotificationsByUserId(user.getId());
    }

    public void readAllNotificationsfromUser(UserId userId) {
        var user = users.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        user.readAllNotifications();
        users.save(user);
    }

    public void deleteAllNotifications(UserId userId) {
        var user = users.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        user.deleteAllNotifications();
        users.save(user);
    }
}
