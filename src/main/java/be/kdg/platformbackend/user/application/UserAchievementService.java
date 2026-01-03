package be.kdg.platformbackend.user.application;

import be.kdg.platformbackend.shared.application.FacadeFriendshipService;
import be.kdg.platformbackend.shared.application.FacadeUserAchievementService;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.user.domain.ProfileVisibility;
import be.kdg.platformbackend.user.domain.UserId;
import be.kdg.platformbackend.user.domain.UserRepository;
import be.kdg.platformbackend.user.domain.userAchievent.UserAchievement;
import be.kdg.platformbackend.user.domain.userAchievent.UserAchievementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class UserAchievementService implements FacadeUserAchievementService {
    private final UserRepository users;
    private final UserAchievementRepository userAchievementRepository;
    private final FacadeFriendshipService friendshipService;


    public UserAchievementService(UserRepository users, UserAchievementRepository userAchievementRepository, FacadeFriendshipService friendshipService) {
        this.users = users;
        this.userAchievementRepository = userAchievementRepository;
        this.friendshipService = friendshipService;
    }

    public List<UserAchievement> getAllUserAchievementsByGameAndUser(UUID gameId, UserId userId) {
        return userAchievementRepository
                .findAllUserAchievementsByGameAndUser(new GameId(gameId), userId)
                .orElse(List.of());
    }

    public List<UserAchievement> getAllUserAchievementsByUserWithAsker(UserId asker, UserId asked) {
        var user= users.findById(asked)
                .orElseThrow(asked::notFound);

        users.findById(asker)
                .orElseThrow(asker::notFound);


        var achievementVisibilitySettings=user.getProfileVisibilitySettings().getAchievements();
        if (asked.equals(asker)
                || achievementVisibilitySettings.equals(ProfileVisibility.PUBLIC)
                || (achievementVisibilitySettings.equals(ProfileVisibility.FRIENDS_ONLY)
                && friendshipService.areFriends(asker, asked))
        ) {
            return user.getUserAchievements();
        }


        return List.of();
    }

    @Override
    public int getTotalAchievementsByUserAndGameId(UserId userId, GameId gameId) {
        return userAchievementRepository.countAllByUserIdAndGameId(userId, gameId);
    }

}
