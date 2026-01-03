package be.kdg.platformbackend.user.api.dto;

import be.kdg.platformbackend.user.domain.NotificationPreference;
import be.kdg.platformbackend.user.domain.ProfileVisibilitySettings;
import be.kdg.platformbackend.user.domain.User;
import be.kdg.platformbackend.user.domain.UserId;
import be.kdg.platformbackend.user.domain.status.UserStatus;

import java.time.LocalDateTime;

public record UserDto (UserId id, String username, String displayName, String email, String bio, double level, int totalPoints, UserStatus status, LocalDateTime lastSeen, ProfileVisibilitySettings profileVisibilitySettings, NotificationPreference notificationPreference) {
    public User toDomain(){
        return new User(id, username, displayName, email, bio, level, totalPoints , status != null ? status : UserStatus.OFFLINE,lastSeen != null ? lastSeen : LocalDateTime.of(1970,1,1,0,0), notificationPreference);
    }
    public static UserDto from(User user){
        return new UserDto(user.getId(), user.getUsername(), user.getDisplayName(), user.getEmail(), user.getBio(), user.getLevel(), user.getTotalPoints(), user.getStatus(), user.getLastSeen(), user.getProfileVisibilitySettings(), user.getNotificationPreference());
    }
}
