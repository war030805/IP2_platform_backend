package be.kdg.platformbackend.user.infrastructure.jpa;

import be.kdg.platformbackend.achievement.infrastructure.userAchievement.jpa.JpaUserAchievementEntity;
import be.kdg.platformbackend.library.infrastructure.jpa.JpaUserLibraryEntity;
import be.kdg.platformbackend.user.domain.User;
import be.kdg.platformbackend.user.domain.UserId;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import jakarta.persistence.*;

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
    @Column
    private String email;
    @Column
    private String bio;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    @JoinColumn(name = "user_id")
    private List<JpaUserLibraryEntity> userLibraries;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    @JoinColumn(name = "user_id")
    private List<JpaUserAchievementEntity> userAchievements;


    protected JpaUserEntity() {}

    public JpaUserEntity(UUID id, String username, String displayname, String email, String bio,
                         List<JpaUserLibraryEntity> userLibraries, List<JpaUserAchievementEntity> userAchievements) {
        this.id = id;
        this.username = username;
        this.displayname = displayname;
        this.email = email;
        this.bio = bio;
        this.userLibraries = userLibraries;
        this.userAchievements = userAchievements;
    }

    public User toDomain(){
        return new User(
                new UserId(this.id),
                this.username,
                this.displayname,
                this.email,
                this.bio,
                userLibraries.stream()
                        .map(JpaUserLibraryEntity::toDomain)
                        .toList(),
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
                user.getUserLibraries().stream()
                        .map(userLibrary -> JpaUserLibraryEntity.fromDomain(userLibrary, user))
                        .toList(),
                user.getUserAchievements().stream()
                        .map(userAchievement -> JpaUserAchievementEntity.fromDomain(userAchievement, user))
                        .toList()
        );
    }

    public void update(User user) {
        this.username = user.getUsername();
        this.displayname = user.getDisplayName();
        this.email = user.getEmail();
        this.bio = user.getBio();
    }
}
