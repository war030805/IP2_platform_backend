package be.kdg.platformbackend.user.infrastructure.jpa;

import be.kdg.platformbackend.library.infrastructure.jpa.JpaOwnedGameEntity;
import be.kdg.platformbackend.notification.infrastructure.jpa.JpaNotificationEntity;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.user.domain.NotificationPreference;
import be.kdg.platformbackend.user.domain.ProfileVisibilitySettings;
import be.kdg.platformbackend.user.domain.User;
import be.kdg.platformbackend.user.domain.UserId;
import be.kdg.platformbackend.user.domain.status.UserStatus;
import be.kdg.platformbackend.user.domain.userAchievent.UserAchievement;
import be.kdg.platformbackend.user.infrastructure.userAchievement.jpa.JpaUserAchievementEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Entity
@Table(name = "users")
public class JpaUserEntity {
    @Id
    @Getter
    private UUID id;
    @Column(nullable = false, unique = true)
    private String username;
    @Column
    private String displayname;
    @Column(nullable = false)
    private String email;
    @Column(nullable = false)
    private String bio;
    @Column(nullable = false)
    private double level;
    @Column(nullable = false)
    private int totalPoints;
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private UserStatus status=UserStatus.OFFLINE;
    @Column(nullable = false)
    private LocalDateTime lastSeen =  LocalDateTime.of(1970, 1, 1, 0, 0);

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    @JoinColumn(name = "user_id")
    private List<JpaUserAchievementEntity> userAchievements;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    @JoinColumn(name = "user_id")
    private List<JpaOwnedGameEntity> ownedGames;

    @ElementCollection
    private List<UUID> favouriteGames;

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @Getter
    @Setter
    private JpaProfileVisibilityEntity userSettings;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private NotificationPreference notificationPreference;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    @JoinColumn(name = "user_id")
    private List<JpaNotificationEntity> notifications;

    protected JpaUserEntity() {
    }

    public JpaUserEntity(UUID id, String username, String displayName, String email, String bio, double level, int totalPoints , UserStatus userStatus, LocalDateTime lastSeen, List<JpaUserAchievementEntity> userAchievements, List<JpaOwnedGameEntity> ownedGames, List<UUID> favouriteGames, NotificationPreference notificationPreference, List<JpaNotificationEntity> notifications) {
        this.id=id;
        this.username = username;
        this.displayname=displayName;
        this.email=email;
        this.bio=bio;
        this.level=level;
        this.totalPoints=totalPoints;
        this.status=userStatus;
        this.lastSeen=lastSeen;
        this.userAchievements=userAchievements;
        this.ownedGames = ownedGames;
        this.favouriteGames = favouriteGames;
        this.notificationPreference = notificationPreference;
        this.notifications = notifications;
    }

    public User toDomain() {
        return new User(
                new UserId(this.id),
                this.username,
                this.displayname,
                this.email,
                this.bio,
                this.level,
                this.totalPoints,
                this.status,
                this.lastSeen,
                userAchievements.stream()
                        .map(JpaUserAchievementEntity::toDomain)
                        .toList(),
                ownedGames.stream()
                        .map(JpaOwnedGameEntity::toDomain)
                        .toList(),
                favouriteGames.stream()
                        .map(GameId::new)
                        .collect(Collectors.toSet()),
                userSettings != null
                        ? userSettings.toDomain()
                        : ProfileVisibilitySettings.defaultSettings(new UserId(this.id)),
                notificationPreference,
                notifications.stream().map(JpaNotificationEntity::toDomain).toList()
        );
    }

    public static JpaUserEntity fromDomain(User user) {
        JpaUserEntity entity = new JpaUserEntity(
                user.getId().id(),
                user.getUsername(),
                user.getDisplayName(),
                user.getEmail(),
                user.getBio(),
                user.getLevel(),
                user.getTotalPoints(),
                user.getStatus() != null ? user.getStatus() : UserStatus.OFFLINE,
                user.getLastSeen() != null ? user.getLastSeen() :  LocalDateTime.of(1970, 1, 1, 0, 0),
                user.getUserAchievements().stream()
                        .map(ua -> JpaUserAchievementEntity.fromDomain(ua, user))
                        .toList(),
                user.getOwnedGames().stream()
                        .map(og -> JpaOwnedGameEntity.fromDomain(og, user))
                        .toList(),
                user.getFavouriteGames().stream()
                        .map(GameId::id)
                        .toList(),
                user.getNotificationPreference(),
                user.getNotifications().stream()
                        .map(JpaNotificationEntity::fromDomain).toList()
        );

        entity.setUserSettings(
                JpaProfileVisibilityEntity.fromDomain(entity, user.getProfileVisibilitySettings())
        );

        return entity;
    }

    public void update(User user) {
        this.username = user.getUsername();
        this.displayname = user.getDisplayName();
        this.email = user.getEmail();
        this.bio = user.getBio();
        this.level = user.getLevel();
        this.totalPoints = user.getTotalPoints();
        this.status = user.getStatus();
        this.lastSeen = user.getLastSeen();
        this.notificationPreference=user.getNotificationPreference();

        Map<UUID, JpaUserAchievementEntity> existingAchievements = this.userAchievements.stream()
                .collect(Collectors.toMap(
                        e -> e.getId().getAchievementId(),
                        e -> e
                ));

        List<JpaUserAchievementEntity> updatedAchievements = new ArrayList<>();
        for (UserAchievement ua : user.getUserAchievements()) {
            UUID id = ua.getAchievementId().id();
            if (existingAchievements.containsKey(id)) {
                JpaUserAchievementEntity entity = existingAchievements.get(id);
                entity.updateFromDomain(ua);
                updatedAchievements.add(entity);
            } else {
                updatedAchievements.add(JpaUserAchievementEntity.fromDomain(ua, user));
            }
        }
        this.userAchievements.clear();
        this.userAchievements.addAll(updatedAchievements);

        Map<UUID, JpaOwnedGameEntity> existingGames = this.ownedGames.stream()
                .collect(Collectors.toMap(
                        g -> g.getId().getGameId(),
                        g -> g
                ));

        if (user.getOwnedGames() != null && !user.getOwnedGames().isEmpty()) {
        List<JpaOwnedGameEntity> updatedGames = new ArrayList<>();
        for (var og : user.getOwnedGames()) {
            UUID gameId = og.getGameId().id();
            if (existingGames.containsKey(gameId)) {
                JpaOwnedGameEntity entity = existingGames.get(gameId);
                entity.update(og);
                updatedGames.add(entity);
            } else {
                updatedGames.add(JpaOwnedGameEntity.fromDomain(og, user));
            }
        }
            this.ownedGames.clear();
            this.ownedGames.addAll(updatedGames);
        }

        this.favouriteGames.clear();
        this.favouriteGames.addAll(
                user.getFavouriteGames().stream()
                        .map(GameId::id)
                        .toList()
        );

        if (this.userSettings != null) {
            this.userSettings.updateFromDomain(user.getProfileVisibilitySettings());
        } else if (user.getProfileVisibilitySettings() != null) {
            this.userSettings = JpaProfileVisibilityEntity.fromDomain(this, user.getProfileVisibilitySettings());
        }

        Map<UUID, JpaNotificationEntity> existingNotifications = this.notifications.stream()
                .collect(Collectors.toMap(
                        JpaNotificationEntity::getId,
                        n -> n
                ));

        List<JpaNotificationEntity> updatedNotifications = new ArrayList<>();
        for (var n : user.getNotifications()) {
            if (existingNotifications.containsKey(n.getNotificationId().id())) {
                JpaNotificationEntity entity = existingNotifications.get(n.getNotificationId().id());
                JpaNotificationEntity.fromDomain(n);
                updatedNotifications.add(entity);
            } else {
                updatedNotifications.add(JpaNotificationEntity.fromDomain(n));
            }
        }

        this.notifications.clear();
        this.notifications.addAll(updatedNotifications);    }
}
