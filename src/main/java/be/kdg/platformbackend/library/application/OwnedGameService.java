package be.kdg.platformbackend.library.application;

import be.kdg.platformbackend.library.api.dto.OwnedGameViewModel;
import be.kdg.platformbackend.library.domain.OwnedGameRepository;
import be.kdg.platformbackend.shared.application.FacadeGamesService;
import be.kdg.platformbackend.shared.domain.NotFoundException;
import be.kdg.platformbackend.shop.api.dto.GameDto;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.user.domain.UserId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class OwnedGameService {
    private final OwnedGameRepository ownedGames;
    private final FacadeGamesService gamesService;

    public OwnedGameService(OwnedGameRepository ownedGames, FacadeGamesService gamesService) {
        this.ownedGames = ownedGames;
        this.gamesService = gamesService;
    }

    public OwnedGameViewModel getOwnedGameByUserIdAndGameId(UserId userId, GameId gameId) {
        var ownedGame= ownedGames.findByGameIdAndUserId(gameId, userId)
                .orElseThrow(() -> NotFoundException.notFoundForCompoundKey(userId, gameId));

        var game = gamesService.findGameByIdOptional(gameId)
                .orElseThrow(gameId::notFound);


        return new OwnedGameViewModel(
                GameDto.from(game),
                userId.id().toString(),
                ownedGame.getHoursPlayed(),
                ownedGame.getLastPlayedTime()
        );
    }

    public List<OwnedGameViewModel> getOwnedGamesByUserId(UserId userId) {
        var ownedGames= this.ownedGames.findByUserId(userId.id())
                .orElse(List.of());

        return ownedGames.stream()
                .map(ownedGame -> {
                    var game = gamesService.findGameByIdOptional(ownedGame.getGameId())
                            .orElseThrow(ownedGame.getGameId()::notFound);

                    return new OwnedGameViewModel(
                            GameDto.from(game),
                            userId.id().toString(),
                            ownedGame.getHoursPlayed(),
                            ownedGame.getLastPlayedTime()
                    );
                })
                .toList();
    }
}
