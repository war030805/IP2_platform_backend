package be.kdg.platformbackend.user.infrastructure.jpa;

import be.kdg.platformbackend.user.domain.User;
import be.kdg.platformbackend.user.domain.UserId;
import be.kdg.platformbackend.user.domain.status.UserStatus;
import be.kdg.platformbackend.user.infrastructure.userAchievement.jpa.JpaUserAchievementEntity;
import jakarta.persistence.*;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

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
    @Enumerated(EnumType.STRING)
    private UserStatus status=UserStatus.OFFLINE;
    @Column(nullable = false)
    private LocalDateTime lastSeen =  LocalDateTime.of(1970, 1, 1, 0, 0);;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    @JoinColumn(name = "user_id")
    private List<JpaUserAchievementEntity> userAchievements;

    protected JpaUserEntity() {}

    public JpaUserEntity(UUID id, String username, String displayname, String email, String bio, double level, UserStatus status, LocalDateTime lastSeen,
                         List<JpaUserAchievementEntity> userAchievements) {
        this.id = id;
        this.username = username;
        this.displayname = displayname;
        this.email = email;
        this.bio = bio;
        this.level = level;
        this.status = status != null ? status : UserStatus.OFFLINE;
        this.lastSeen = lastSeen != null ? lastSeen :  LocalDateTime.of(1970, 1, 1, 0, 0);;
        this.userAchievements = userAchievements;
    }

    public User toDomain() {
        return new User(
                new UserId(this.id),
                this.username,
                this.displayname,
                this.email,
                this.bio,
                this.level,
                this.status,
                this.lastSeen,
                userAchievements.stream()
                        .map(JpaUserAchievementEntity::toDomain)
                        .toList()
        );
    }

    public static JpaUserEntity fromDomain(User user){
        return new JpaUserEntity(
                user.getId().id(),
                user.getUsername(),
                user.getDisplayName(),
                user.getEmail(),
                user.getBio(),
                user.getLevel(),
                user.getStatus() != null ? user.getStatus() : UserStatus.OFFLINE,
                user.getLastSeen() != null ? user.getLastSeen() :  LocalDateTime.of(1970, 1, 1, 0, 0),
                user.getUserAchievements().stream()
                        .map(userAchievement -> JpaUserAchievementEntity.fromDomain(userAchievement, user))
                        .toList());
    }

    public void update(User user) {
        this.username = user.getUsername();
        this.displayname = user.getDisplayName();
        this.email = user.getEmail();
        this.bio = user.getBio();
        this.status = user.getStatus();
        this.userAchievements=user.getUserAchievements().stream()
                .map(userAchievement -> JpaUserAchievementEntity.fromDomain(userAchievement, user))
                .toList();
    }
}
