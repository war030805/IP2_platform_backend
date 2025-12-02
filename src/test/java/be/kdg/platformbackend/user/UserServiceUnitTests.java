package be.kdg.platformbackend.user;
import be.kdg.platformbackend.user.application.UserService;
import be.kdg.platformbackend.user.domain.User;
import be.kdg.platformbackend.user.domain.UserId;
import be.kdg.platformbackend.user.domain.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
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
        User user = new User(new UserId(UUID.randomUUID()), "JohnDoe", "John Doe", "john@test.com", "Bio", null, List.of());

        sut.create(user);

        verify(userRepository, times(1)).create(user);
    }

    @Test
    void shouldReturnUserWhenFound() {
        UUID id = UUID.randomUUID();
        UserId userId = new UserId(id);
        User user = new User(userId, "JohnDoe", "John Doe", "john@test.com", "Bio", null, List.of());

        when(userRepository.findById(userId.id())).thenReturn(Optional.of(user));

        User result = sut.findById(userId.id());

        assertThat(result).isEqualTo(user);
        verify(userRepository, times(1)).findById(userId.id());
    }

    @Test
    void shouldThrowNotFoundExceptionWhenUserNotFound() {
        UUID id = UUID.randomUUID();
        UserId userId = new UserId(id);

        when(userRepository.findById(userId.id())).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> sut.findById(userId.id())); // NotFoundException
        verify(userRepository, times(1)).findById(userId.id());
    }

    @Test
    void shouldUpdateUser() {
        User user = new User(new UserId(UUID.randomUUID()), "JaneDoe", "Jane Doe", "jane@test.com", "Bio", null, List.of());

        sut.update(user);

        verify(userRepository, times(1)).update(user);
    }

    @Test
    void shouldThrowExceptionWhenRepositoryFailsOnUpdate() {
        User user = new User(new UserId(UUID.randomUUID()), "JaneDoe", "Jane Doe", "jane@test.com", "Bio", null, List.of());

        doThrow(new RuntimeException("DB error")).when(userRepository).update(user);

        assertThrows(RuntimeException.class, () -> sut.update(user));
        verify(userRepository, times(1)).update(user);
    }

}
