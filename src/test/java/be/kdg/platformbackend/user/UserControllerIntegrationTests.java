package be.kdg.platformbackend.user;

import be.kdg.platformbackend.user.domain.NotificationPreference;
import be.kdg.platformbackend.user.domain.User;
import be.kdg.platformbackend.user.domain.UserId;
import be.kdg.platformbackend.user.domain.status.UserStatus;
import be.kdg.platformbackend.user.infrastructure.DbUserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Disabled
class UserControllerIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DbUserRepository userRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    @Test
    void addUser_shouldReturnOkAndPersistUser() throws Exception {
        // Arrange
        User user = new User(new UserId(UUID.randomUUID()),
                "JohnDoe", "John Doe", "john@test.com", "Bio",1, 10, UserStatus.ONLINE, LocalDateTime.now(), NotificationPreference.NONE);

        // Act & Assert
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(user)))
                .andExpect(status().isOk());

        assertThat(userRepository.findById(user.getId())).isPresent();
    }

    @Test
    void getUserById_shouldReturnUser() throws Exception {
        // Arrange
        User user = new User(new UserId(UUID.randomUUID()),"JohnDoe", "John Doe", "john@test.com", "Bio",1, 10, UserStatus.ONLINE, LocalDateTime.now(), NotificationPreference.NONE);
        userRepository.create(user);

        // Act & Assert
        mockMvc.perform(get("/api/users/" + user.getId().id()))
                .andExpect(status().isOk());
    }

    @Test
    void getUserById_shouldReturnNotFoundWhenUserDoesNotExist() throws Exception {
        // Arrange
        UUID randomId = UUID.randomUUID();

        // Act & Assert
        mockMvc.perform(get("/api/users/" + randomId))
                .andExpect(status().is4xxClientError());
    }
}
