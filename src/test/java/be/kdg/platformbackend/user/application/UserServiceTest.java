package be.kdg.platformbackend.user.application;

import be.kdg.platformbackend.game.domain.GameId;
import be.kdg.platformbackend.user.domain.UserId;
import be.kdg.platformbackend.user.domain.UserRepository;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {
    @InjectMocks
    private UserService sut;

    @Mock
    private UserRepository userRepository;

    public void shouldUpdateProgress() {
        GameId gameId= GameId.random();
        UserId userId= UserId.random();

        AchievementId achievementId= AchievementId.random();
    }

}