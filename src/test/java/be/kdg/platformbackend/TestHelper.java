package be.kdg.platformbackend;

import be.kdg.platformbackend.chat.domain.ChatType;
import be.kdg.platformbackend.chat.domain.Message;
import be.kdg.platformbackend.chat.domain.MessageType;
import be.kdg.platformbackend.chat.infrastructure.jpa.JpaMessageEntity;
import be.kdg.platformbackend.chat.infrastructure.jpa.JpaMessageRepository;
import be.kdg.platformbackend.friends.domain.Friendship;
import be.kdg.platformbackend.friends.infrastructure.jpa.JpaFriendshipEntity;
import be.kdg.platformbackend.friends.infrastructure.jpa.JpaFriendshipRepository;
import be.kdg.platformbackend.library.domain.OwnedGame;
import be.kdg.platformbackend.library.infrastructure.jpa.JpaOwnedGameRepository;
import be.kdg.platformbackend.lobby.domain.Lobby;
import be.kdg.platformbackend.lobby.domain.LobbyId;
import be.kdg.platformbackend.lobby.domain.LobbyStatus;
import be.kdg.platformbackend.lobby.domain.lobbyInvite.LobbyInvite;
import be.kdg.platformbackend.lobby.domain.lobbyInvite.LobbyInviteId;
import be.kdg.platformbackend.lobby.infrastructure.jpa.JpaLobbyEntity;
import be.kdg.platformbackend.lobby.infrastructure.jpa.JpaLobbyInviteEntity;
import be.kdg.platformbackend.lobby.infrastructure.jpa.JpaLobbyInviteRepository;
import be.kdg.platformbackend.lobby.infrastructure.jpa.JpaLobbyRepository;
import be.kdg.platformbackend.shop.domain.game.*;
import be.kdg.platformbackend.shop.infrastructure.jpa.game.JpaAchievementEntity;
import be.kdg.platformbackend.shop.infrastructure.jpa.game.JpaAchievementsRepository;
import be.kdg.platformbackend.shop.infrastructure.jpa.game.JpaGameEntity;
import be.kdg.platformbackend.shop.infrastructure.jpa.game.JpaGameRepository;
import be.kdg.platformbackend.user.domain.*;
import be.kdg.platformbackend.user.domain.status.UserStatus;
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

import java.time.LocalDateTime;
import java.util.*;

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

    @Autowired
    private JpaLobbyInviteRepository jpaLobbyInviteRepository;

    @Autowired
    private JpaFriendshipRepository jpaFriendshipRepository;

    @Autowired
    private JpaMessageRepository jpaMessageRepository;

    private final Random random= new Random();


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
        return createGame("name",
                "des",
                "image",
                List.of(),
                1,
                GameStatus.AVAILABLE,
                Money.of(10),
                Money.ZERO,
                "url",
                "url",
                100,
                10);

    }

    public Game createGame(String name, String description, String image, List<GameGenre> genres, int rating,
                           GameStatus status, Money price, Money reducedPrice, String backendStartUrl, String frontendStartUrl, int maxPlayers,
                           int minPlayers) {
        var game= new JpaGameEntity(
                UUID.randomUUID(),
                name,
                description,
                image,
                genres,
                rating,
                status,
                price.amount(),
                reducedPrice.amount(),
                backendStartUrl,
                frontendStartUrl,
                new ArrayList<>(),
                maxPlayers,
                minPlayers
        );

        jpaGameRepository.save(game);
        return JpaGameEntity.toDomain(game);
    }

    public User createUser() {
        return createUser("username", "dis", "email","bio",1, 10, UserStatus.ONLINE, LocalDateTime.now());
    }

    public User createUser(String username, String displayname, String email, String bio,double level, int totalPoints, UserStatus status, LocalDateTime lastSeen) {
        UserId userId = new UserId(UUID.randomUUID());

        User domainUser = new User(
                userId,
                username,
                displayname,
                email,
                bio,
                level,
                totalPoints,
                status,
                lastSeen,
                NotificationPreference.NONE
        );

        JpaUserEntity entity = JpaUserEntity.fromDomain(domainUser);

        jpaUserRepository.save(entity);

        return entity.toDomain();
    }

    public User createUser(String username, String displayname, String email, String bio,double level, int totalPoints,
                           UserStatus status, LocalDateTime lastSeen,
                           ProfileVisibility statistics, ProfileVisibility achievements, ProfileVisibility progression) {
        UserId userId = UserId.random();

        User domainUser = new User(
                userId,
                username,
                displayname,
                email,
                bio,
                level,
                totalPoints,
                status,
                lastSeen,
                List.of(),
                List.of(),
                Set.of(),
                new ProfileVisibilitySettings(userId, statistics, achievements, progression),
                NotificationPreference.NONE,
                List.of()
        );

        JpaUserEntity entity = JpaUserEntity.fromDomain(domainUser);

        jpaUserRepository.save(entity);

        return entity.toDomain();
    }

    public Lobby createPublicLobby(User user, Game game) {
        var lobby= new JpaLobbyEntity(
                UUID.randomUUID(),
                game.getId().id(),
                user.getId().id(),
                new ArrayList<>(),
                LobbyStatus.AWAITING_PLAYERS,
                game.getMaxPlayers(),
                game.getMinPlayers(),
                null,
                false,
                0
        );
        jpaLobbyRepository.save(lobby);
        return lobby.toDomain();
    }


    public Lobby createPublicLobby(User host, Game game, List<User> members) {
        var lobby= new JpaLobbyEntity(
                UUID.randomUUID(),
                game.getId().id(),
                host.getId().id(),
                members.stream()
                        .map(user -> user.getId().id())
                        .toList(),
                LobbyStatus.AWAITING_PLAYERS,
                game.getMaxPlayers(),
                game.getMinPlayers(),
                null,
                false,
                0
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
        jpaLobbyInviteRepository.deleteAll();
        jpaFriendshipRepository.deleteAll();
        jpaMessageRepository.deleteAll();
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
                AchievementType.WIN,
                jpaGame
        );
        jpaAchievementsRepository.save(achievement);
        return achievement.toDomain();
    }

    public User addAchievementProgress(
            User user,
            Achievement achievement,
            int progress
    ) {
        user.addAchievementProgress(achievement, progress);

        jpaUserRepository.save(JpaUserEntity.fromDomain(user));

        return getUser(user.getId());
    }

    @Transactional
    public UserAchievement createUserAchievement(User user, Achievement achievement, int currentProgress) {
        var jpaUser = jpaUserRepository.getReferenceById(user.getId().id());
        var jpaAchievement = jpaAchievementsRepository.getReferenceById(achievement.getId().id());

        var userAchievement = new JpaUserAchievementEntity(
                new JpaUserAchievementId(jpaUser.toDomain().getId(), jpaAchievement.toDomain().getId()),
                currentProgress,
                LocalDateTime.now()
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

    public LobbyInvite createLobbyInvite(User inviter, User invited, Lobby lobby) {
        return createLobbyInvite(inviter, invited, lobby, LocalDateTime.now());
    }

    public LobbyInvite createLobbyInvite(User inviter, User invited, Lobby lobby, LocalDateTime inviteDateTime) {
        var lobbyInvite= new JpaLobbyInviteEntity(
                UUID.randomUUID(),
                lobby.getId().id(),
                invited.getId().id(),
                inviter.getId().id(),
                inviteDateTime,
                false,
                false
        );

        jpaLobbyInviteRepository.save(lobbyInvite);

        return lobbyInvite.toDomain();
    }

    public LobbyInvite getLobbyInvite(LobbyInviteId lobbyInviteId) {
        return jpaLobbyInviteRepository.findById(lobbyInviteId.id())
                .map(JpaLobbyInviteEntity::toDomain)
                .orElseThrow(lobbyInviteId::notFound);
    }

    public User createRandomUser() {
        return createUser(genRandomString(), genRandomString(), genRandomString(), genRandomString(), 0,0,
                UserStatus.ONLINE, LocalDateTime.now());

    }

    public User createRandomUser(ProfileVisibility statistics, ProfileVisibility achievements, ProfileVisibility progression) {
        return createUser(genRandomString(), genRandomString(), genRandomString(), genRandomString(), 0,0,
                UserStatus.ONLINE, LocalDateTime.now(), statistics, achievements, progression);

    }

    private String genRandomString() {
        String SALTCHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ1234567890";
        StringBuilder salt = new StringBuilder();
        while (salt.length() < 18) { // length of the random string.
            int index = (int) (random.nextFloat() * SALTCHARS.length());
            salt.append(SALTCHARS.charAt(index));
        }
        return salt.toString();
    }


    public Friendship createFriendship(User user1, User user2) {
        var friendship= new JpaFriendshipEntity(
                UUID.randomUUID(),
                user1.getId().id(),
                user2.getId().id(),
                LocalDateTime.now()
        );

        jpaFriendshipRepository.save(friendship);
        return JpaFriendshipEntity.toDomain(friendship);
    }

    public Message createRandomMessage(User sender, Friendship friendship, LocalDateTime sendTime) {
        var message= new JpaMessageEntity(
                UUID.randomUUID(),
                friendship.getId().id(),
                genRandomString(),
                sendTime,
                sender.getId().id(),
                ChatType.FRIENDS,
                MessageType.PERSON
        );


        jpaMessageRepository.save(message);

        return message.toDomain();
    }


    public Message createRandomMessage(User sender, Lobby lobby, LocalDateTime sendTime) {
        var message= new JpaMessageEntity(
                UUID.randomUUID(),
                lobby.getId().id(),
                genRandomString(),
                sendTime,
                sender.getId().id(),
                ChatType.LOBBY,
                MessageType.PERSON
        );


        jpaMessageRepository.save(message);

        return message.toDomain();
    }

    public Lobby createPrivateLobby(User host, Game game) {
        var lobby= new JpaLobbyEntity(
                UUID.randomUUID(),
                game.getId().id(),
                host.getId().id(),
                List.of(),
                LobbyStatus.AWAITING_PLAYERS,
                game.getMaxPlayers(),
                game.getMinPlayers(),
                null,
                true,
                0
        );
        jpaLobbyRepository.save(lobby);
        return lobby.toDomain();
    }

    public List<User> createRandomUsers(int count,Game ... games) {
        return Arrays.stream(new Object[count])
                .map(ignored -> createRandomUserWithOwnedGames(games))
                .toList();
    }

    public List<Message> createRandomMessages(Lobby lobby, List<User> users, int count) {
        return Arrays.stream(new Object[count])
                .map(ignored -> {
                    var randomIndex= random.nextInt(users.size());
                    var randomUser= users.get(randomIndex);

                    return createRandomMessage(randomUser, lobby, LocalDateTime.now());
                })
                .toList();
    }

    @Transactional
    public List<Message> findAllMessagesByLobbyId(LobbyId id) {
        return jpaMessageRepository.findAllByChatIdAndType(id.id(), ChatType.LOBBY)
                .stream()
                .map(JpaMessageEntity::toDomain)
                .toList();
    }

    @Transactional
    public Optional<Lobby> findLobbyByLobbyId(LobbyId id) {
        return jpaLobbyRepository.findById(id.id())
                .map(JpaLobbyEntity::toDomain);
    }

    public List<Lobby> createRandomPublicLobbiesForGame(int count, Game game) {
        return Arrays.stream(new Object[count])
                .map(ignored -> {
                    var host= createRandomUser();
                    return createPublicLobby(host, game);
                })
                .toList();
    }

    public List<Lobby> createRandomPrivateLobbiesForGame(int count, Game game) {
        return Arrays.stream(new Object[count])
                .map(ignored -> {
                    var host= createRandomUser();
                    return createPrivateLobby(host, game);
                })
                .toList();
    }

    public Achievement createRandomAchievement(Game game) {
        return createAchievement(
                game,
                genRandomString(),
                genRandomString(),
                random.nextInt(1000),
                random.nextInt(1000)
        );
    }

    @Transactional
    public UserAchievement createRandomUserAchievement(User user, Achievement achievement) {
        return createUserAchievement(
                user,
                achievement,
                random.nextInt(achievement.getMaxProgress())
        );
    }

    public Game createRandomGame() {
        return createGame(genRandomString(), genRandomString(), genRandomString(), List.of(), random.nextInt(5),
                GameStatus.AVAILABLE, Money.ZERO, Money.ZERO, "", "", 10, 5);
    }

    public List<LobbyInvite> createLobbyInvites(User inviter, User invited, Lobby lobby, int count) {
        return Arrays.stream(new Object[count])
                .map(ignored -> createLobbyInvite(inviter, invited, lobby, LocalDateTime.now()))
                .toList();
    }

    public List<LobbyInvite> createRandomLobbyInvites(User invited, int count) {
        return Arrays.stream(new Object[count])
                .map(ignored -> {
                    var inviter=createRandomUser();
                    Lobby lobby= createRandomLobby(inviter);
                    return createLobbyInvite(inviter, invited, lobby);
                })
                .toList();
    }

    public List<LobbyInvite> createRandomLobbyInvites(int count) {
        return Arrays.stream(new Object[count])
                .map(ignored -> {
                    var invited= createRandomUser();
                    var inviter=createRandomUser();
                    Lobby lobby= createRandomLobby(inviter);
                    return createLobbyInvite(inviter, invited, lobby);
                })
                .toList();
    }

    private Lobby createRandomLobby(User host) {
        var game= createRandomGame();
        return createPublicLobby(host, game);
    }

    public User createRandomUserWithOwnedGames(List<Game> games) {
        UserId userId = UserId.random();

        List<UserAchievement> userAchievements= games.stream()
                .flatMap(g -> g.getAchievements().stream()
                        .map(a -> new UserAchievement(a.getId(), 0, null)))
                .toList();

        List<OwnedGame> ownedGames= games.stream()
                .map(g -> new OwnedGame(g.getId(),0,null))
                .toList();

        User domainUser = new User(
                userId,
                genRandomString(),
                genRandomString(),
                genRandomString(),
                genRandomString(),
                0,
                0,
                UserStatus.ONLINE,
                LocalDateTime.now(),
                userAchievements,
                ownedGames,
                Set.of(),
                ProfileVisibilitySettings.defaultSettings(userId),
                NotificationPreference.NONE,
                new ArrayList<>()
        );

        JpaUserEntity entity = JpaUserEntity.fromDomain(domainUser);

        jpaUserRepository.save(entity);
        return domainUser;
    }

    public User createRandomUserWithOwnedGamesWithHoursPlayed(List<Game> games) {
        UserId userId = UserId.random();

        List<UserAchievement> userAchievements= games.stream()
                .flatMap(g -> g.getAchievements().stream()
                        .map(a -> new UserAchievement(a.getId(), 0, null)))
                .toList();

        List<OwnedGame> ownedGames= games.stream()
                .map(g -> new OwnedGame(g.getId(), random.nextInt(1000), LocalDateTime.now()))
                .toList();

        User domainUser = new User(
                userId,
                genRandomString(),
                genRandomString(),
                genRandomString(),
                genRandomString(),
                0,
                0,
                UserStatus.ONLINE,
                LocalDateTime.now(),
                userAchievements,
                ownedGames,
                Set.of(),
                ProfileVisibilitySettings.defaultSettings(userId),
                NotificationPreference.NONE,
                new ArrayList<>()
        );

        JpaUserEntity entity = JpaUserEntity.fromDomain(domainUser);

        jpaUserRepository.save(entity);
        return domainUser;
    }

    public User createRandomUserWithOwnedGames(Game ... games) {
        return createRandomUserWithOwnedGames(Arrays.stream(games).toList());
    }

    public List<Game> createRandomGames(int count) {
        return Arrays.stream(new Object[count])
                .map(ignored -> createRandomGame())
                .toList();
    }

    public Game createRandomGameWithGameGenres(int gameGenresCount) {
        if (gameGenresCount>GameGenre.values().length) {
            throw new RuntimeException();
        }
        List<GameGenre> genres= new ArrayList<>(gameGenresCount);
        for (int i = 0; i < gameGenresCount; i++) {
            getUniqueGameGenre(genres);
        }

        return createGame(
                genRandomString(),
                genRandomString(),
                genRandomString(),
                genres,
                random.nextInt(5),
                GameStatus.AVAILABLE,
                Money.ZERO,
                Money.ZERO,
                "",
                "",
                10,
                5);
    }

    private void getUniqueGameGenre(List<GameGenre> genres) {
        GameGenre gameGenre;
        var gameGenres= GameGenre.values();
        do {
            gameGenre= gameGenres[random.nextInt(gameGenres.length)];
        } while (genres.contains(gameGenre));

        genres.add(gameGenre);
    }

    public List<Game> createRandomGamesWithGameGenres(int count, int maxGameGenresCount) {
        return Arrays.stream(new Object[count])
                .map(ignored -> createRandomGameWithGameGenres(random.nextInt(1, maxGameGenresCount)))
                .toList();
    }
}
