package be.kdg.platformbackend.lobby.application;

import be.kdg.platformbackend.lobby.api.dto.LobbyInviteDto;
import be.kdg.platformbackend.lobby.domain.LobbyId;
import be.kdg.platformbackend.lobby.domain.LobbyRepository;
import be.kdg.platformbackend.lobby.domain.lobbyInvite.LobbyInvite;
import be.kdg.platformbackend.lobby.domain.lobbyInvite.LobbyInviteId;
import be.kdg.platformbackend.lobby.domain.lobbyInvite.LobbyInviteRepository;
import be.kdg.platformbackend.shared.application.FacadeFindByIdOptionalUserService;
import be.kdg.platformbackend.shared.application.FacadeGamesService;
import be.kdg.platformbackend.notification.application.NotificationService;
import be.kdg.platformbackend.user.domain.UserId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class LobbyInviteService {
    private final LobbyInviteRepository lobbyInviteRepository;
    private final FacadeFindByIdOptionalUserService findByIdOptionalUserService;
    private final LobbyRepository lobbyRepository;
    private final FacadeGamesService gamesService;

    private final NotificationService notificationService;

    public LobbyInviteService(LobbyInviteRepository lobbyInviteRepository, FacadeFindByIdOptionalUserService findByIdOptionalUserService, LobbyRepository lobbyRepository, FacadeGamesService gamesService, NotificationService notificationService) {
        this.lobbyInviteRepository = lobbyInviteRepository;
        this.findByIdOptionalUserService = findByIdOptionalUserService;
        this.lobbyRepository = lobbyRepository;
        this.gamesService = gamesService;
        this.notificationService = notificationService;
    }


    public LobbyInviteDto addLobbyInvite(UserId inviterId, UserId invitedId, LobbyId lobbyId) {
        var inviter= findByIdOptionalUserService.findByIdOptional(inviterId)
                .orElseThrow(inviterId::notFound);

        var invited= findByIdOptionalUserService.findByIdOptional(invitedId)
                .orElseThrow(invitedId::notFound);

        var lobby=lobbyRepository.findById(lobbyId)
                .orElseThrow(lobbyId::notFound);

        var game= gamesService.findGameByIdOptional(lobby.getGameId())
                        .orElseThrow(lobby.getGameId()::notFound);

        notificationService.sendLobbyInvite(inviter, invited, lobby, game);

        findByIdOptionalUserService.saveUserWithNotifications(invited);

        var lobbyInvite= new LobbyInvite(
                invitedId,
                inviterId,
                lobbyId
        );
        lobbyInviteRepository.save(
                lobbyInvite
        );

        return new LobbyInviteDto(inviter.getDisplayName(), lobbyId.id(), game.getName(), lobbyInvite.getId().id());
    }

    public List<LobbyInviteDto> getLobbyInvitesOfLast10Seconds(UserId userId) {
        findByIdOptionalUserService.findByIdOptional(userId)
                .orElseThrow(userId::notFound);

        List<LobbyInvite> lobbyInvites= lobbyInviteRepository.
                findLobbyInvitesByUserIdSeenInlastTime(userId, false, LocalDateTime.now().minusSeconds(10));

        return toDto(lobbyInvites);
    }

    public void setSeen(LobbyInviteId lobbyInviteId) {
        var lobbyInvite= lobbyInviteRepository.findById(lobbyInviteId)
                .orElseThrow(lobbyInviteId::notFound);

        lobbyInvite.alreadySeen();

        lobbyInviteRepository.save(lobbyInvite);
    }

    public List<LobbyInviteDto> getLobbyInvitesOfLobbyForUser(LobbyId lobbyId, UserId userId) {
        findByIdOptionalUserService.findByIdOptional(userId)
                .orElseThrow(userId::notFound);

        List<LobbyInvite> lobbyInvites= lobbyInviteRepository.findLobbyInvitesByUserIdAndLobbyId(userId, lobbyId);

        return toDto(lobbyInvites);
    }

    private List<LobbyInviteDto> toDto(List<LobbyInvite> lobbyInvites) {
        return lobbyInvites.stream()
                .map(l -> {
                    var lobby= lobbyRepository.findById(l.getLobbyId())
                            .orElseThrow(l.getLobbyId()::notFound);

                    var game= gamesService.findGameByIdOptional(lobby.getGameId())
                            .orElseThrow(lobby.getGameId()::notFound);

                    var inviter= findByIdOptionalUserService.findByIdOptional(l.getInviterId())
                            .orElseThrow(l.getInviterId()::notFound);

                    return new LobbyInviteDto(inviter.getDisplayName(), lobby.getId().id(), game.getName(), l.getId().id());
                })
                .toList();
    }
}
