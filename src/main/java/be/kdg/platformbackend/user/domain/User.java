package be.kdg.platformbackend.user.domain;

import be.kdg.platformbackend.library.domain.OwnedGame;
import be.kdg.platformbackend.notification.domain.Notification;
import be.kdg.platformbackend.shared.domain.DuplicateValuesException;
import be.kdg.platformbackend.shop.domain.game.Achievement;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.user.domain.status.UserStatus;
import be.kdg.platformbackend.user.domain.userAchievent.UserAchievement;
import lombok.Getter;
import org.jmolecules.ddd.annotation.AggregateRoot;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Getter
@AggregateRoot
public class User {
    private final UserId id;
    private String username;
    private String displayName;
    private String email;
    private String bio;
    private double level;
    private int totalPoints;
    private UserStatus status;
    private LocalDateTime lastSeen;
    private Set<GameId> favouriteGames = new HashSet<>();
    private List<UserAchievement> userAchievements = new ArrayList<>();
    private List<OwnedGame> ownedGames = new ArrayList<>();
    private ProfileVisibilitySettings profileVisibilitySettings;

    private NotificationPreference notificationPreference;
    private List<Notification> notifications = new ArrayList<>();

    public User(UserId userId, String username, String displayName, String email, String bio, double level, int totalPoints, UserStatus status, LocalDateTime lastSeen, List<UserAchievement> userAchievements, List<OwnedGame> ownedGames, Set<GameId> favouriteGames, ProfileVisibilitySettings profileVisibilitySettings, NotificationPreference notificationPreference, List<Notification> notifications) {
        this.id=userId;
        this.username = username;
        this.notificationPreference = notificationPreference;
        this.displayName = (displayName.isEmpty()) ? username : displayName;
        this.email = email;
        this.bio = bio;
        this.level = level;
        this.totalPoints = totalPoints;
        this.status=status;
        this.lastSeen=lastSeen;
        this.userAchievements=new ArrayList<>(userAchievements);
        this.ownedGames=new ArrayList<>(ownedGames);
        this.favouriteGames=new HashSet<>(favouriteGames);
        this.profileVisibilitySettings=profileVisibilitySettings;
        this.notifications = (notifications != null) ? new ArrayList<>(notifications) : new ArrayList<>();
    }

    public User(UserId id, String username, String displayName, String email, String bio, double level, int totalPoints , UserStatus status, LocalDateTime lastSeen, NotificationPreference notificationPreference) {
        this.id=id;
        this.username = username;
        this.notificationPreference = notificationPreference;
        this.displayName = (displayName.isEmpty()) ? username : displayName;
        this.email = email;
        this.bio = bio;
        this.level=level;
        this.totalPoints=totalPoints;
        this.status = status != null ? status : UserStatus.OFFLINE;
        this.lastSeen = lastSeen != null ? lastSeen :  LocalDateTime.of(1970, 1, 1, 0, 0);
        this.profileVisibilitySettings=ProfileVisibilitySettings.defaultSettings(this.getId());
    }

    public void configureUsername(String username) {
        this.username = username;
    }

    public void configureDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public void configureEmail(String email) {
        this.email = email;
    }

    public void configureBio(String bio) {
        this.bio = bio;
    }

    private void setOnline(){this.status = UserStatus.ONLINE;}
    public void setOffline(){this.status = UserStatus.OFFLINE;}

    public void heartbeat() {
        setOnline();
        this.lastSeen = LocalDateTime.now();
    }

    public boolean wantsToBeMailed(){
        return notificationPreference.equals(NotificationPreference.EMAIL);
    }

    public boolean wantsToBeNotifiedByPlatform(){
        return notificationPreference.equals(NotificationPreference.PLATFORM);
    }

    public void addAchievementProgress(Achievement achievement, int amount) {

        UserAchievement ua = userAchievements.stream()
                .filter(a -> a.getAchievementId().equals(achievement.getId()))
                .findFirst()
                .orElseGet(() -> {
                    UserAchievement created = new UserAchievement(achievement.getId());
                    userAchievements.add(created);
                    return created;
                });

        ua.addProgress(amount, achievement.getMaxProgress());
    }

    public void addOwnedGame(GameId gameId) {
        ownedGames.add(new OwnedGame(gameId,0, null));
    }

    public void addAchievement(UserAchievement achievement) {
        this.userAchievements.add(achievement);
    }

    public void updateOwnedGame(GameId gameId, int hoursPlayed) {
        var game=ownedGames.stream()
                .filter(g -> g.getGameId().equals(gameId))
                .findFirst()
                .orElseThrow(gameId::notFound);

        game.updateHoursUserPlayedGame(hoursPlayed);
    }

    public void addOwnedGames(List<GameId> gameIds) {
        gameIds.forEach(this::addOwnedGame);
    }

    public void addFavoriteGame(GameId gameId) {
        if (favouriteGames.contains(gameId)) {
            throw new DuplicateValuesException(gameId.toString());
        }
        favouriteGames.add(gameId);
    }

    public void unFavoriteGame(GameId gameId) {
        var removed=favouriteGames.remove(gameId);
        if (!removed) {
            throw gameId.notFound();
        }
    }

    public void updateProfileVisibilitySettings(ProfileVisibility statistics, ProfileVisibility achievements, ProfileVisibility progress) {
        this.profileVisibilitySettings.updateSettings(statistics, achievements, progress);
    }

    public boolean stillOnlineOrSeenInLastTime(LocalDateTime checkTime) {
        if (status.equals(UserStatus.OFFLINE)) {
            return false;
        }

        return lastSeen.isAfter(checkTime);
    }

    public void addTotalPoints(int points) {
        this.totalPoints += points;
    }

    public void subtractPoints(int points) {
        this.totalPoints -= points;
    }

    public void addNotification(Notification notification) {
        this.notifications.add(notification);
    }

    public User createUserToSendWhenAreNotFriends() {
        return new User(
                id,
                username,
                displayName,
                email,
                bio,
                level,
                totalPoints,
                null,
                null,
                userAchievements,
                ownedGames,
                favouriteGames,
                profileVisibilitySettings,
                notificationPreference,
                notifications
        );
    }

    public void readAllNotifications() {
        this.notifications.forEach(Notification::read);
    }

    public void deleteAllNotifications() {
        this.notifications=new ArrayList<>();
    }

    public boolean ownsGame(GameId gameId) {
        return ownedGames.stream()
                .anyMatch(ownedGame -> ownedGame.getGameId().equals(gameId));
    }
}
