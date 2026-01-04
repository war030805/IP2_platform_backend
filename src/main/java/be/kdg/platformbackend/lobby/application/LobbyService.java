package be.kdg.platformbackend.lobby.application;

import be.kdg.platformbackend.analytics.domain.socialAnalytics.LobbyInviteStatus;
import be.kdg.platformbackend.analytics.domain.socialAnalytics.SocialAnalyticType;
import be.kdg.platformbackend.library.api.dto.GameStart;
import be.kdg.platformbackend.lobby.api.dto.UserLobbyDto;
import be.kdg.platformbackend.lobby.application.lobbyEventPublisher.LobbyEventPublisher;
import be.kdg.platformbackend.lobby.domain.Lobby;
import be.kdg.platformbackend.lobby.domain.LobbyException;
import be.kdg.platformbackend.lobby.domain.LobbyId;
import be.kdg.platformbackend.lobby.domain.LobbyRepository;
import be.kdg.platformbackend.lobby.domain.lobbyInvite.LobbyInvite;
import be.kdg.platformbackend.lobby.domain.lobbyInvite.LobbyInviteRepository;
import be.kdg.platformbackend.shared.application.*;
import be.kdg.platformbackend.shop.domain.game.Game;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.user.domain.User;
import be.kdg.platformbackend.user.domain.UserId;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class LobbyService implements FacadeLobbyService {
    private final LobbyRepository lobbies;
    private final LobbyInviteRepository lobbyInviteRepository;

    private final FacadeFindByIdOptionalUserService findByIdOptionalUserService;
    private final FacadeGamesService gamesService;
    private final FacadeUserAnalyticsService userAnalyticsService;
    private final FacadeLobbyInviteAnalyticsService lobbyInviteAnalyticsService;
    private final RestClient restClient;

    private final LobbyEventPublisher lobbyEventPublisher;
    private final FacadeUserService facadeUserService;

    public LobbyService(LobbyRepository lobbies, FacadeFindByIdOptionalUserService findByIdOptionalUserService, FacadeGamesService gamesService, FacadeLobbyInviteAnalyticsService lobbyInviteAnalyticsService, RestClient.Builder builder, LobbyInviteRepository lobbyInviteRepository, FacadeUserAnalyticsService userAnalyticsService, LobbyEventPublisher lobbyEventPublisher, FacadeUserService facadeUserService) {
        this.lobbies = lobbies;
        this.lobbyInviteAnalyticsService = lobbyInviteAnalyticsService;
        this.lobbyInviteRepository = lobbyInviteRepository;
        this.findByIdOptionalUserService = findByIdOptionalUserService;
        this.gamesService = gamesService;
        this.userAnalyticsService = userAnalyticsService;
        this.restClient = builder.build();
        this.lobbyEventPublisher = lobbyEventPublisher;
        this.facadeUserService = facadeUserService;
    }

    public Lobby create(GameId gameId, UserId host) {
        var hostUser=findByIdOptionalUserService.findByIdOptional(host)
                .orElseThrow(host::notFound); //gewoon om te kijken dat die al bestaat of niet
        if(this.findByGameIdAndHost(gameId, host) != null) throw new LobbyException("Player cannot create another lobby while hosting one");

        var game = gamesService.findGameByIdOptional(gameId)
                .orElseThrow(gameId::notFound);

        if (!hostUser.ownsGame(gameId)) {
            throw new LobbyException("cannot start lobby for game you dont own");
        }
        Lobby lobby = new Lobby(
                new LobbyId(UUID.randomUUID()),
                gameId,
                host,
                game.getMaxPlayers(),
                game.getMinPlayers(),
                game.getFrontendStartUrl()
        );

        this.lobbies.save(lobby);
        this.userAnalyticsService.sendUserActivityToAnalyticsPlatform(host.toString(), LocalDateTime.now(), null, null);

        return lobby;
    }

    public Lobby findByGameIdAndHost(GameId gameId, UserId host) {
        return this.lobbies.findByGameIdPlayerOne(gameId.id(), host.id()).orElse(null);
    }

    public Lobby joinLobby(UserId userId, LobbyId lobbyId) {
        var lobby = lobbies.findById(lobbyId)
                .orElseThrow(lobbyId::notFound);

        var user= findByIdOptionalUserService.findByIdOptional(userId)
                        .orElseThrow(userId::notFound);

        if (!user.ownsGame(lobby.getGameId())) {
            throw new LobbyException("cannot start lobby for game you dont own");
        }

        if (lobby.isPrivateLobby()) {
            List<LobbyInvite> lobbyInvites=lobbyInviteRepository.findLobbyInvitesByUserIdAndLobbyId(userId, lobbyId);

            if (lobbyInvites.isEmpty()) {
                throw new LobbyException("you have no invite to the lobby");
            }

            lobbyInviteAnalyticsService.sendLobbyInviteStatsToAnalyticsPlatform(lobbyId.toString(), LocalDateTime.now(), LobbyInviteStatus.ACCEPTED,SocialAnalyticType.LOBBY_INVITE);
        }

        lobbyEventPublisher.userJoinedLobby(lobby, user);

        lobby.join(userId);

        lobbies.save(lobby);



        return lobby;
    }

    public String startGame(LobbyId lobbyId, UserId hostId, Jwt token) {
        var lobby=lobbies.findById(lobbyId)
                .orElseThrow(lobbyId::notFound);

        if (!lobby.getHost().equals(hostId)) {
            throw new LobbyException("only host can start game");
        }

        var members = facadeUserService.findUsersByIds(lobby.getMembers());
        var host = facadeUserService.findById(lobby.getHost());

                lobby.canStartGame();
        var game = gamesService.findGameByIdOptional(lobby.getGameId())
                .orElseThrow(lobby.getGameId()::notFound);

        GameStart gameStart;

        if (game.getBackendStartUrl() != null) {
            gameStart = restClient.post()
                    .uri(game.getBackendStartUrl())
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .headers(headers -> headers.setBearerAuth(token.getTokenValue()))
                    .body(new GameStart(
                            game.getId().id(),
                            UserLobbyDto.fromUser(host),
                            members.stream()
                                    .map(UserLobbyDto::fromUser)
                                    .toList(),
                            null))
                    .retrieve()
                    .body(GameStart.class);
        } else {
            String randomId = UUID.randomUUID().toString();

            gameStart = new GameStart(
                    game.getId().id(),
                    UserLobbyDto.fromUser(host),
                    members.stream()
                            .map(UserLobbyDto::fromUser)
                            .toList(),
                    randomId
            );
        }

        if (gameStart==null) {
            throw new LobbyException("could not start game");
        }
        String gameUrl = game.getFrontendStartUrl() + "/" + gameStart.urlFrontEnd();

        GameStart updatedGameStart = new GameStart(
                gameStart.gameId(),
                gameStart.host(),
                gameStart.members(),
                gameUrl
        );

        lobbyEventPublisher.lobbyStartgame(lobby);
        lobby.canStartGame(updatedGameStart);
        lobbies.save(lobby);
        sendUserActivityAnalytics(hostId, lobby, game);

        return updatedGameStart.urlFrontEnd();
    }

    private void sendUserActivityAnalytics(UserId host, Lobby lobby, Game game) {
        lobby.getMembers().forEach(member ->
            userAnalyticsService.sendUserActivityToAnalyticsPlatform(member.id().toString(), LocalDateTime.now(), lobby.getGameId().toString(), game.getName())
        );
        userAnalyticsService.sendUserActivityToAnalyticsPlatform(host.toString(), LocalDateTime.now(), lobby.getGameId().toString(), game.getName());
    }


    public List<Lobby> getAllLobbiesFromGameId(GameId gameId, UserId playerId) {
        findByIdOptionalUserService.findByIdOptional(playerId)
                .orElseThrow(playerId::notFound);

        return lobbies.findByGameId(gameId);
    }

    public Lobby getLobby(LobbyId lobbyId) {
        return lobbies.findById(lobbyId)
                .orElseThrow(lobbyId::notFound);
    }

    @Override
    public Optional<Boolean> isPartOfLobbyOptional(UserId posMember, LobbyId lobbyId) {
        return lobbies.findById(lobbyId)
                .map(l -> l.isPartOfLobby(posMember));
    }

    public Lobby leaveLobby(UserId userId, LobbyId lobbyId) {
        var leaver= findByIdOptionalUserService.findByIdOptional(userId)
                .orElseThrow(userId::notFound);

        var lobby= lobbies.findById(lobbyId)
                .orElseThrow(lobbyId::notFound);

        var remove= leaveLobby(lobby, leaver);

        if (remove) {
            lobbies.delete(lobbyId);
        } else {
            lobbies.save(lobby);
        }

        return lobby;
    }

    private boolean leaveLobby(Lobby lobby, User leaver) {
        var lastHost= lobby.getHost();

        boolean remove=lobby.leave(leaver.getId());

        if (remove) {
            lobbyEventPublisher.lobbyRemovedEventPublisher(lobby.getId());
            return true;
        }

        var currentHost= lobby.getHost();

        var currentHostUser= findByIdOptionalUserService.findByIdOptional(currentHost)
                .orElseThrow(currentHost::notFound);

        lobbyEventPublisher.playerLeftLobbyEventPublisher(lobby,leaver,currentHostUser, lastHost);

        return false;
    }
    @Override
    public Optional<Lobby> findByIdOptional(LobbyId lobbyId) {
        return lobbies.findById(lobbyId);
    }

    public Lobby setLobbyPrivate(LobbyId lobbyId, UserId host) {
        var lobby= lobbies.findById(lobbyId)
                .orElseThrow(lobbyId::notFound);

        findByIdOptionalUserService.findByIdOptional(host)
                        .orElseThrow(host::notFound);

        lobby.setPrivate(host);

        lobbyEventPublisher.lobbySetPrivateEvent(lobby);

        lobbies.save(lobby);

        return lobby;
    }

    public Lobby setLobbyPublic(LobbyId lobbyId, UserId host) {
        var lobby= lobbies.findById(lobbyId)
                .orElseThrow(lobbyId::notFound);

        findByIdOptionalUserService.findByIdOptional(host)
                .orElseThrow(host::notFound);

        lobby.setPublic(host);

        lobbyEventPublisher.lobbySetPublicEvent(lobby);

        lobbies.save(lobby);

        return lobby;
    }

    public void checkMembersStillInLobbies() {
        this.lobbies.findAllLobbiesStillAwaitingPlayers().forEach(this::checkMembersStillInLobby);
    }

    private void checkMembersStillInLobby(Lobby lobby) {
        var members= lobby.getMembersWithHost();

        var remove= false;
        for (var memberId: members) {
            var checkTime= LocalDateTime.now().minusMinutes(1).minusSeconds(15);
            var member= findByIdOptionalUserService.findByIdOptional(memberId)
                    .orElseThrow(memberId::notFound);

            if (member.stillOnlineOrSeenInLastTime(checkTime)) continue;


            remove=leaveLobby(lobby, member) || remove;
        }

        if (remove) {
            lobbies.delete(lobby.getId());
        } else {
            lobbies.save(lobby);
        }
    }


    public List<Lobby> getAllPublicLobbiesFromGameId(GameId gameId, UserId playerId) {
        findByIdOptionalUserService.findByIdOptional(playerId)
                .orElseThrow(playerId::notFound);

        return lobbies.findAllPublicLobbiesByGameId(gameId);
    }

    public void addBotToLobby(LobbyId lobbyId, UserId fromToken) {
        var lobby= lobbies.findById(lobbyId)
                .orElseThrow(lobbyId::notFound);

        findByIdOptionalUserService.findByIdOptional(fromToken)
                .orElseThrow(fromToken::notFound);

        lobby.addBot();

        lobbies.save(lobby);
    }

    public void removeBotFromLobby(LobbyId lobbyId, UserId fromToken) {
        var lobby= lobbies.findById(lobbyId)
                .orElseThrow(lobbyId::notFound);

        findByIdOptionalUserService.findByIdOptional(fromToken)
                .orElseThrow(fromToken::notFound);

        lobby.removeBot();

        lobbies.save(lobby);
    }

    public List<Lobby> findAllLobbiesWhereIsPartOf(UserId userId) {
        findByIdOptionalUserService.findByIdOptional(userId)
                .orElseThrow(userId::notFound);

        return lobbies.findAllLobbiesWhereIsPartOf(userId);
    }

    public boolean isPartOfLobby(LobbyId lobbyId, UserId userId) {
        findByIdOptionalUserService.findByIdOptional(userId)
                .orElseThrow(userId::notFound);

        var lobby= lobbies.findById(lobbyId)
                .orElseThrow(lobbyId::notFound);

        return lobby.isPartOfLobby(userId);
    }
}
