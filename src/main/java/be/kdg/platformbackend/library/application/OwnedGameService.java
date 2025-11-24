package be.kdg.platformbackend.library.application;

import be.kdg.platformbackend.library.domain.OwnedGame;
import be.kdg.platformbackend.library.domain.OwnedGameRepository;
import be.kdg.platformbackend.shared.domain.NotFoundException;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.user.domain.UserId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class OwnedGameService {
    private final OwnedGameRepository ownedGames;

    public OwnedGameService(OwnedGameRepository ownedGames) {
        this.ownedGames = ownedGames;
    }

    public void update(UUID userId, UUID gameId, int hoursPlayed) {
        OwnedGame ownedGame = this.ownedGames.findByGameIdAndUserId(gameId, userId).orElseThrow(() -> new NotFoundException("Owned game not found"));
        ownedGame.updateHoursUserPlayedGame(hoursPlayed);

        this.ownedGames.update(ownedGame);
    }

    public OwnedGame getOwnedGameByUserIdAndGameId(UserId userId,GameId gameId) {
        return ownedGames.findByGameIdAndUserId(userId.id(), gameId.id()).orElseThrow(() -> new NotFoundException("Owned game not found"));
    }

    public List<OwnedGame> getOwnedGamesByUserId(UserId userId) {
        return this.ownedGames.findByUserId(userId.id()).orElseThrow(() -> new NotFoundException("Owned game not found"));
    }


}
