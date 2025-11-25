package be.kdg.platformbackend.user.application;

import be.kdg.platformbackend.achievement.domain.achievement.AchievementId;
import be.kdg.platformbackend.shared.domain.NotFoundException;
import be.kdg.platformbackend.user.domain.User;
import be.kdg.platformbackend.user.domain.UserId;
import be.kdg.platformbackend.user.domain.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class UserService {
    private final UserRepository users;

    public UserService(UserRepository users) {
        this.users = users;
    }

    public void create(User user){
        this.users.create(user);
    }

    public User findById(UUID userId){
        return this.users.findById(userId).orElseThrow(() -> new NotFoundException("User not found"));
    }

    public void update(User user){
        this.users.update(user);
    }

    public void updateAchievementProgress(UserId userId, AchievementId achievementId, int progress) {
        var user=users.findById(userId)
                .orElseThrow(userId::notFound);

        user.updateProgress(achievementId, progress);

        users.update(user);
    }
}
