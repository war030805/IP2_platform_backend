package be.kdg.platformbackend;

import be.kdg.platformbackend.library.infrastructure.jpa.JpaOwnedGameRepository;
import be.kdg.platformbackend.lobby.domain.Lobby;
import be.kdg.platformbackend.lobby.domain.LobbyStatus;
import be.kdg.platformbackend.lobby.infrastructure.jpa.JpaLobbyEntity;
import be.kdg.platformbackend.lobby.infrastructure.jpa.JpaLobbyRepository;
import be.kdg.platformbackend.shop.domain.game.Achievement;
import be.kdg.platformbackend.shop.domain.game.Game;
import be.kdg.platformbackend.shop.domain.game.GameStatus;
import be.kdg.platformbackend.shop.domain.game.Money;
import be.kdg.platformbackend.shop.infrastructure.jpa.game.JpaAchievementEntity;
import be.kdg.platformbackend.shop.infrastructure.jpa.game.JpaAchievementsRepository;
import be.kdg.platformbackend.shop.infrastructure.jpa.game.JpaGameEntity;
import be.kdg.platformbackend.shop.infrastructure.jpa.game.JpaGameRepository;
import be.kdg.platformbackend.user.domain.User;
import be.kdg.platformbackend.user.domain.UserId;
import be.kdg.platformbackend.user.domain.userAchievent.UserAchievement;
import be.kdg.platformbackend.user.infrastructure.jpa.JpaUserEntity;
import be.kdg.platformbackend.user.infrastructure.jpa.JpaUserRepository;
import be.kdg.platformbackend.user.infrastructure.userAchievement.jpa.JpaUserAchievementEntity;
import be.kdg.platformbackend.user.infrastructure.userAchievement.jpa.JpaUserAchievementId;
import be.kdg.platformbackend.user.infrastructure.userAchievement.jpa.JpaUserAchievementRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.oidc.StandardClaimNames;
import org.springframework.stereotype.Component;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

@Component
public class TestHelper {

    @Autowired
    private JpaGameRepository jpaGameRepository;

    @Autowired
    private JpaUserRepository jpaUserRepository;

    @Autowired
    private JpaLobbyRepository jpaLobbyRepository;

    @Autowired
    private JpaAchievementsRepository jpaAchievementsRepository;

    @Autowired
    private JpaUserAchievementRepository jpaUserAchievementRepository;

    @Autowired
    private JpaOwnedGameRepository jpaOwnedGameRepository;


    public RequestPostProcessor getKeySecured(UserId userId) {
        return jwt().authorities(List.of(new SimpleGrantedAuthority("user"),
                        new SimpleGrantedAuthority("owner")))
                .jwt(jwt -> jwt
                        .claim(StandardClaimNames.SUB, userId.id().toString())
                        .claim(StandardClaimNames.GIVEN_NAME, "givenName")
                        .claim(StandardClaimNames.FAMILY_NAME, "familyName")
                        .claim(StandardClaimNames.EMAIL, "email")
                );
    }

    public Game createGame() {
        var game= new JpaGameEntity(
                UUID.randomUUID(),
                "name",
                "des",
                "image",
                List.of(),
                1,
                GameStatus.AVAILABLE,
                Money.of(10).amount(),
                Money.ZERO.amount(),
                "url"
        );
        jpaGameRepository.save(game);

        return JpaGameEntity.toDomain(game);
    }

    public User createUser() {
        return createUser("username", "dis", "email","bio");
    }

    public User createUser(String username, String displayname, String email, String bio) {
        UserId userId = new UserId(UUID.randomUUID());

        User domainUser = new User(
                userId,
                username,
                displayname,
                email,
                bio
        );

        JpaUserEntity entity = JpaUserEntity.fromDomain(domainUser);

        jpaUserRepository.save(entity);

        return entity.toDomain();
    }

    public Lobby createLobby(User user, Game game) {
        var lobby= new JpaLobbyEntity(
                UUID.randomUUID(),
                game.getId().id(),
                user.getId().id(),
                null,
                LobbyStatus.AWAITING_PLAYERS
        );
        jpaLobbyRepository.save(lobby);
        return lobby.toDomain();
    }

    public void cleanUp() {
        jpaOwnedGameRepository.deleteAll();
        jpaUserAchievementRepository.deleteAll();
        jpaAchievementsRepository.deleteAll();
        jpaGameRepository.deleteAll();
        jpaUserRepository.deleteAll();
        jpaLobbyRepository.deleteAll();
    }

    public Achievement createAchievement(Game game, String name, String description, int maxProgress, int points) {
        var jpaGame= jpaGameRepository.findById(game.getId().id())
                .orElseThrow(() -> game.getId().notFound());
        var achievement = new JpaAchievementEntity(
                UUID.randomUUID(),
                name,
                description,
                maxProgress,
                points,
                jpaGame
        );
        jpaAchievementsRepository.save(achievement);
        return achievement.toDomain();
    }

    public UserAchievement createUserAchievement(User user, Achievement achievement, int currentProgress) {
        var userAchievement = new JpaUserAchievementEntity(
                new JpaUserAchievementId(user.getId(), achievement.getId()),
                achievement.getMaxProgress(),
                currentProgress
        );

        jpaUserAchievementRepository.save(userAchievement);

        return userAchievement.toDomain();
    }

    @Transactional
    public User getUser(UserId userId) {
        var jpaUser= jpaUserRepository.findById(userId.id())
                .orElseThrow(userId::notFound);
        return jpaUser.toDomain();
    }
}
