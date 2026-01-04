package be.kdg.platformbackend;

import be.kdg.platformbackend.friends.domain.Friendship;
import be.kdg.platformbackend.friends.domain.id.FriendshipId;
import be.kdg.platformbackend.lobby.domain.Lobby;
import be.kdg.platformbackend.lobby.domain.LobbyId;
import be.kdg.platformbackend.lobby.domain.LobbyStatus;
import be.kdg.platformbackend.shop.domain.game.Game;
import be.kdg.platformbackend.shop.domain.game.GameStatus;
import be.kdg.platformbackend.shop.domain.game.Money;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.user.domain.NotificationPreference;
import be.kdg.platformbackend.user.domain.User;
import be.kdg.platformbackend.user.domain.UserId;
import be.kdg.platformbackend.user.domain.status.UserStatus;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.oidc.StandardClaimNames;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.*;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

public class UnitTestHelper {


    public static User createUser(String username, String displayname, String email, String bio,double level, int totalPoints, UserStatus status, LocalDateTime lastSeen) {
        UserId userId = new UserId(UUID.randomUUID());

        return new User(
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
    }

    public static User createOnlineRandomUser() {
        return createRandomUser(UserStatus.ONLINE, LocalDateTime.now());

    }

    public static User createRandomUser(UserStatus userStatus, LocalDateTime lastSeenTime) {
        return createUser(genRandomString(), genRandomString(), genRandomString(), genRandomString(), 0, 10,
                userStatus, lastSeenTime);

    }

    private static String genRandomString() {
        String SALTCHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ1234567890";
        StringBuilder salt = new StringBuilder();
        Random rnd = new Random();
        while (salt.length() < 18) { // length of the random string.
            int index = (int) (rnd.nextFloat() * SALTCHARS.length());
            salt.append(SALTCHARS.charAt(index));
        }
        return salt.toString();
    }

    public static Game createRandomGame() {
        return new Game(
                GameId.random(),
                genRandomString(),
                genRandomString(),
                genRandomString(),
                List.of(),
                new Random().nextInt(),
                GameStatus.AVAILABLE,
                Money.ZERO,
                Money.ZERO,
                genRandomString(),
                genRandomString(),
                20,
                10,
                List.of()
        );
    }

    public static Game createRandomGame(int maxPlayers, int minPlayers) {
        return new Game(
                GameId.random(),
                genRandomString(),
                genRandomString(),
                genRandomString(),
                List.of(),
                new Random().nextInt(),
                GameStatus.AVAILABLE,
                Money.ZERO,
                Money.ZERO,
                genRandomString(),
                genRandomString(),
                maxPlayers,
                minPlayers,
                List.of()
        );
    }

    public static Lobby createAwaitingPublicLobby(User user, Game game) {
        return new Lobby(
                LobbyId.random(),
                game.getId(),
                user.getId(),
                game.getMaxPlayers(),
                game.getMinPlayers()
        );
    }

    public static Lobby createAwaitingPublicLobby(User user, Game game, List<User> members) {
        return new Lobby(
                LobbyId.random(),
                game.getId(),
                user.getId(),
                LobbyStatus.AWAITING_PLAYERS,
                game.getMaxPlayers(),
                game.getMinPlayers(),
                new HashSet<>(members.stream().map(User::getId).toList()),
                "",
                false,
                0
        );
    }

    public static Lobby createPublicLobby(User user, Game game, List<User> members, LobbyStatus lobbyStatus) {
        return new Lobby(
                LobbyId.random(),
                game.getId(),
                user.getId(),
                lobbyStatus,
                game.getMaxPlayers(),
                game.getMinPlayers(),
                new HashSet<>(members.stream().map(User::getId).toList()),
                "",
                false,
                0
        );
    }

    public static Friendship createFriendship(User user1, User user2) {
        return new Friendship(
                FriendshipId.random(),
                user1.getId(),
                user2.getId(),
                LocalDateTime.now()
        );
    }

    public static List<User> createRandomOnlineUsers(int count) {
        return Arrays.stream(new Object[count])
                .map(ignored -> createOnlineRandomUser())
                .toList();
    }

    public static List<User> createRandomUsers(int count, UserStatus userStatus,LocalDateTime lastSeenTime) {
        return Arrays.stream(new Object[count])
                .map(ignored -> createRandomUser(userStatus, lastSeenTime))
                .toList();
    }

    public static List<User> createOnlineRandomUsers(int count) {
        return Arrays.stream(new Object[count])
                .map(ignored -> createOnlineRandomUser())
                .toList();
    }

    public static Jwt createToken(UserId userId) {
        Instant now = Instant.now();

        Map<String, Object> headers = Map.of("alg", "none");

        // Claims die je app vaak gebruikt
        Map<String, Object> claims = new HashMap<>();
        claims.put("sub", userId.id().toString());
        claims.put("given_name", "givenName");
        claims.put("family_name", "familyName");
        claims.put("email", "email@test.be");

        return new Jwt(
                "test-token",
                now,
                now.plusSeconds(3600),
                headers,
                claims
        );
    }
}
