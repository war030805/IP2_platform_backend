package be.kdg.platformbackend.user.domain;

import be.kdg.platformbackend.user.domain.status.UserStatus;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UserTest {

    @Test
    void shouldAddTotalPoints() {
        // Arrange
        User user = new User(new UserId(UUID.randomUUID()), "testuser", "test", "test@example.com", "bio", 1, 100, UserStatus.OFFLINE, null, NotificationPreference.EMAIL);
        int initialPoints = user.getTotalPoints();
        int pointsToAdd = 50;

        // Act
        user.addTotalPoints(pointsToAdd);

        // Assert
        assertEquals(initialPoints + pointsToAdd, user.getTotalPoints());
    }

}