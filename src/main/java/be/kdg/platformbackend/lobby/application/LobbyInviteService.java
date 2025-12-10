package be.kdg.platformbackend.lobby.application;

import be.kdg.platformbackend.lobby.api.dto.LobbyInviteDto;
import be.kdg.platformbackend.lobby.domain.LobbyId;
import be.kdg.platformbackend.lobby.domain.LobbyRepository;
import be.kdg.platformbackend.lobby.domain.lobbyInvite.LobbyInvite;
import be.kdg.platformbackend.lobby.domain.lobbyInvite.LobbyInviteRepository;
import be.kdg.platformbackend.shared.application.FacadeGamesService;
import be.kdg.platformbackend.shared.application.FacadeUserService;
import be.kdg.platformbackend.shared.application.NotificationService;
import be.kdg.platformbackend.user.domain.UserId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class LobbyInviteService {
    private final LobbyInviteRepository lobbyInviteRepository;
    private final FacadeUserService userService;
    private final LobbyRepository lobbyRepository;
    private final FacadeGamesService gamesService;

    private final NotificationService notificationService;

    public LobbyInviteService(LobbyInviteRepository lobbyInviteRepository, FacadeUserService userService, LobbyRepository lobbyRepository, FacadeGamesService gamesService, NotificationService notificationService) {
        this.lobbyInviteRepository = lobbyInviteRepository;
        this.userService = userService;
        this.lobbyRepository = lobbyRepository;
        this.gamesService = gamesService;
        this.notificationService = notificationService;
    }


    public LobbyInviteDto addLobbyInvite(UserId inviterId, UserId invitedId, LobbyId lobbyId) {
        var inviter=userService.findById(inviterId); //gewoon om te checken dat het bestaat
        var invited=userService.findById(invitedId);
        var lobby=lobbyRepository.findById(lobbyId)
                .orElseThrow(lobbyId::notFound);

        var game= gamesService.findGameById(lobby.getGameId());

        notificationService.sendLobbyInvite(inviter, invited, lobby, game);

        lobbyInviteRepository.save(
                new LobbyInvite(
                        invitedId,
                        inviterId,
                        lobbyId
                )
        );

        return new LobbyInviteDto(inviter.getDisplayName(), lobbyId.id(), game.getName());
    }

    public List<LobbyInviteDto> getLobbyInvitesOfLast10Seconds(UserId userId) {
        userService.findById(userId);

        List<LobbyInvite> lobbyInvites= lobbyInviteRepository.
                findLobbyInvitesByUserIdSeenInlastTime(userId, false, LocalDateTime.now().minusSeconds(10));

        lobbyInvites.forEach(LobbyInvite::alreadySeen);

        lobbyInviteRepository.saveAll(lobbyInvites);

        return lobbyInvites.stream()
                .map(l -> {
                    var lobby= lobbyRepository.findById(l.getLobbyId())
                            .orElseThrow(l.getLobbyId()::notFound);

                    var game= gamesService.findGameById(lobby.getGameId());

                    var inviter= userService.findById(l.getInviterId());

                    return new LobbyInviteDto(inviter.getDisplayName(), lobby.getId().id(), game.getName());
                })
                .toList();
    }
}
