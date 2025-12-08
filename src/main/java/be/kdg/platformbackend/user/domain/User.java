package be.kdg.platformbackend.user.domain;

import be.kdg.platformbackend.library.domain.OwnedGame;
import be.kdg.platformbackend.shared.domain.DuplicateValuesException;
import be.kdg.platformbackend.shop.domain.game.Achievement;
import be.kdg.platformbackend.shop.domain.identifiers.AchievementId;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.user.domain.status.UserStatus;
import be.kdg.platformbackend.user.domain.userAchievent.UserAchievement;
import lombok.Getter;
import org.jmolecules.ddd.annotation.AggregateRoot;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.*;

@Getter
@AggregateRoot
public class User {
    private final UserId id;
    private String username;
    private String displayName;
    private String email;
    private String bio;
    private double level;
    private UserStatus status;
    private LocalDateTime lastSeen;
    private final Set<GameId> favouriteGames;
    private final List<UserAchievement> userAchievements;
    private final List<OwnedGame> ownedGames;
    private final ProfileVisibilitySettings profileVisibilitySettings;

    public User(UserId id, String username, String displayName, String email, String bio,
                List<UserAchievement> userAchievements, List<OwnedGame> ownedGames, Set<GameId> favouriteGames, ProfileVisibilitySettings profileVisibilitySettings) {
        this.id = id;
        this.username = username;
        this.displayName = displayName;
        this.email = email;
        this.bio = bio;
        this.level = level;
        this.userAchievements = userAchievements;
        this.status = UserStatus.OFFLINE;
        this.lastSeen = LocalDateTime.of(1970, 1, 1, 0, 0);;
        this.ownedGames = new ArrayList<>(ownedGames);
        this.favouriteGames = favouriteGames;
        this.profileVisibilitySettings =
                profileVisibilitySettings != null
                        ? profileVisibilitySettings
                        : new ProfileVisibilitySettings(id);
    }

    public User(UserId id, String username, String displayName, String email, String bio, double level, UserStatus status, LocalDateTime lastSeen, List<UserAchievement> userAchievements) {
        this.id = id;
        this.username = username;
        this.displayName = displayName;
        this.email = email;
        this.bio = bio;
        this.level = level;
        this.status = status;
        this.lastSeen = lastSeen;
        this.userAchievements = userAchievements;
    }

    public User(UserId id, String username, String displayName, String email, String bio, double level) {
        this.id = id;
        this.username = username;
        this.displayName = displayName;
        this.email = email;
        this.bio = bio;
        this.level = level;
        this.userAchievements = new ArrayList<>();
        this.ownedGames = new ArrayList<>();
        this.favouriteGames = new HashSet<>();
        this.profileVisibilitySettings = new ProfileVisibilitySettings(id);
        this.status = UserStatus.OFFLINE;
        this.lastSeen = LocalDateTime.of(1970, 1, 1, 0, 0);;
    }

    public User(UserId id, String username, String displayName, String email, String bio, double level, UserStatus userStatus, LocalDateTime localDateTime) {
        this.id = id;
        this.username = username;
        this.displayName = displayName;
        this.email = email;
        this.bio = bio;
        this.level = level;
        this.userAchievements = new ArrayList<>();
        this.status = userStatus;
        this.lastSeen = localDateTime;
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

    public void addUserAchievement(List<Achievement> achievements) {
        this.userAchievements.addAll(achievements.stream()
                .map(a -> new UserAchievement(0, a.getMaxProgress(), a.getId()))
                .toList()
        );
    }

    public void AchievementProgress(AchievementId achievementId, int progress) {
        var achievement= userAchievements.stream()
                .filter(a -> a.getAchievementId().equals(achievementId))
                .findFirst()
                .orElseThrow(achievementId::notFound);

        achievement.updateProgress(progress);
    }

    public void addOwnedGame(GameId gameId) {
        ownedGames.add(new OwnedGame(gameId,0));
    }

    public void updateOwnedGame(GameId gameId, int hoursPlayed) {
        var game=ownedGames.stream()
                .filter(g -> g.getGameId().equals(gameId))
                .findFirst()
                .orElseThrow(gameId::notFound);

        game.updateHoursUserPlayedGame(hoursPlayed);
    }

    public void addOwnedGames(List<UUID> gameIds) {
        gameIds.forEach(i -> addOwnedGame(new GameId(i)));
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
}
