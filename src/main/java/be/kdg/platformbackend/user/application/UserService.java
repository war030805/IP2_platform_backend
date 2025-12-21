package be.kdg.platformbackend.user.application;

import be.kdg.platformbackend.shared.application.FacadeUserService;
import be.kdg.platformbackend.shared.domain.NotFoundException;
import be.kdg.platformbackend.shop.domain.game.Achievement;
import be.kdg.platformbackend.shop.domain.game.Game;
import be.kdg.platformbackend.shop.domain.identifiers.AchievementId;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.user.domain.ProfileVisibility;
import be.kdg.platformbackend.user.domain.User;
import be.kdg.platformbackend.user.domain.UserId;
import be.kdg.platformbackend.user.domain.UserRepository;
import be.kdg.platformbackend.user.domain.status.UserStatus;
import be.kdg.platformbackend.user.domain.userAchievent.UserAchievement;
import be.kdg.platformbackend.user.domain.userAchievent.UserAchievementRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class UserService implements FacadeUserService {
    private final UserRepository users;
    private final UserAchievementRepository userAchievementRepository;

    public UserService(UserRepository users, UserAchievementRepository userAchievementRepository) {
        this.users = users;
        this.userAchievementRepository = userAchievementRepository;
    }

    public void create(User user){
        this.users.create(user);
    }

    public User findById(UserId userId) {
        return this.users.findById(userId)
                .orElseThrow(userId::notFound);
    }

    @Override
    public Optional<User> findByIdOptional(UserId userId) {
        return users.findById(userId);
    }

    public void update(User user){
        this.users.update(user);
    }

    @Override
    public Optional<User> findByUserEmailOptional(String customerEmail) {
        return this.users.findByUserEmail(customerEmail);
    }

    @Override
    public Optional<UserAchievement> getAllUserAchievementsByGameAndUserOptional(AchievementId achievementId, UserId userId) {
        return userAchievementRepository.findAllUserAchievementsByAchievementAndUser(achievementId, userId);
    }

    public void updateAchievementProgress(UserId userId, AchievementId achievementId, int progress) {
        User user= users.findById(userId)
                .orElseThrow(userId::notFound);

        user.achievementProgress(achievementId, progress);

        users.save(user);
    }

    @Override
    public Optional<User> addOwnedGames(UserId id, List<GameId> gameIds) {
        return findByIdOptional(id)
                .map(u -> {
                    u.addOwnedGames(gameIds);

                    users.save(u);
                    return u;
                });
    }

    @Override
    public Optional<User> makePurchaseGames(UserId userId, List<Achievement> achievements) {
        return findByIdOptional(userId)
                .map(u -> {
                    u.addUserAchievement(achievements);

                    users.save(u);
                    return u;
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

    public List<UserAchievement> getAllUserAchievementsByGameAndUser(UUID gameId, UserId userId) {
        return userAchievementRepository
                .findAllUserAchievementsByGameAndUser(new GameId(gameId), userId)
                .orElse(List.of());
    }
}
