package be.kdg.platformbackend.user.infrastructure.jpa;

import be.kdg.platformbackend.user.domain.ProfileVisibility;
import be.kdg.platformbackend.user.domain.ProfileVisibilitySettings;
import be.kdg.platformbackend.user.domain.UserId;
import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "profile_visibilities")
public class JpaProfileVisibilityEntity {
    @Id
    private UUID id;

    @OneToOne
    @MapsId
    @JoinColumn(name = "user_id")
    private JpaUserEntity user;

    @Enumerated(EnumType.STRING)
    private ProfileVisibility statistics;

    @Enumerated(EnumType.STRING)
    private ProfileVisibility achievements;

    @Enumerated(EnumType.STRING)
    private ProfileVisibility progress;

    protected JpaProfileVisibilityEntity() {
    } // for JPA

    public JpaProfileVisibilityEntity(JpaUserEntity user,
                                      ProfileVisibility statistics,
                                      ProfileVisibility achievements,
                                      ProfileVisibility progress) {
        this.user = user;
        this.statistics = statistics;
        this.achievements = achievements;
        this.progress = progress;
    }

    public static JpaProfileVisibilityEntity fromDomain(JpaUserEntity user, ProfileVisibilitySettings profileVisibilitySettings) {
        return new JpaProfileVisibilityEntity(
                user,
                profileVisibilitySettings.getStatistics(),
                profileVisibilitySettings.getAchievements(),
                profileVisibilitySettings.getProgress()
        );
    }

    public ProfileVisibilitySettings toDomain() {
        return new ProfileVisibilitySettings(
                new UserId(user.getId()),
                statistics,
                achievements,
                progress
        );
    }

    public void updateFromDomain(ProfileVisibilitySettings settings) {
        this.statistics = settings.getStatistics();
        this.achievements = settings.getAchievements();
        this.progress = settings.getProgress();
    }
}
