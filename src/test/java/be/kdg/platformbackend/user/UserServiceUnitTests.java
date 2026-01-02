package be.kdg.platformbackend.user;

import be.kdg.platformbackend.user.application.UserService;
import be.kdg.platformbackend.user.domain.NotificationPreference;
import be.kdg.platformbackend.user.domain.User;
import be.kdg.platformbackend.user.domain.UserId;
import be.kdg.platformbackend.user.domain.UserRepository;
import be.kdg.platformbackend.user.domain.status.UserStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceUnitTests {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService sut;

    @Test
    void shouldCreateUser() {
        // Arrange
        User user = new User(new UserId(UUID.randomUUID()),
                "JohnDoe", "John Doe", "john@test.com", "Bio",1, 10, UserStatus.ONLINE, LocalDateTime.now(), NotificationPreference.NONE);

        // Act
        sut.create(user);

        // Assert
        verify(userRepository, times(1)).create(user);
    }

    @Test
    void shouldReturnUserWhenFound() {
        // Arrange
        UUID id = UUID.randomUUID();
        UserId userId = new UserId(id);
        User user = new User(new UserId(UUID.randomUUID()),
                "JohnDoe", "John Doe", "john@test.com", "Bio",1, 10, UserStatus.ONLINE, LocalDateTime.now(), NotificationPreference.NONE);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        // Act
        User result = sut.findById(userId);

        // Assert
        assertThat(result).isEqualTo(user);
        verify(userRepository, times(1)).findById(userId);
    }

    @Test
    void shouldThrowNotFoundExceptionWhenUserNotFound() {
        // Arrange
        UUID id = UUID.randomUUID();
        UserId userId = new UserId(id);

        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () -> sut.findById(userId));
        verify(userRepository, times(1)).findById(userId);
    }

    @Test
    void shouldUpdateUser() {
        // Arrange
        User user = new User(new UserId(UUID.randomUUID()),
                "JaneDoe", "Jane Doe", "jane@test.com", "Bio",1, 10, UserStatus.ONLINE, LocalDateTime.now(), NotificationPreference.NONE);

        // Act
        sut.update(user);

        // Assert
        verify(userRepository, times(1)).update(user);
    }

    @Test
    void shouldThrowExceptionWhenRepositoryFailsOnUpdate() {
        // Arrange
        User user = new User(new UserId(UUID.randomUUID()),
                "JaneDoe", "Jane Doe", "jane@test.com", "Bio",1, 10, UserStatus.ONLINE, LocalDateTime.now(), NotificationPreference.NONE);


        // Act & Assert
        doThrow(new RuntimeException("DB error")).when(userRepository).update(user);

        assertThrows(RuntimeException.class, () -> sut.update(user));
        verify(userRepository, times(1)).update(user);
    }

}
