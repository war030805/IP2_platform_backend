package be.kdg.platformbackend.shop.application;

import be.kdg.platformbackend.friends.domain.Friendship;
import be.kdg.platformbackend.shared.application.FacadeFindByIdOptionalUserService;
import be.kdg.platformbackend.shared.application.FacadeFriendshipService;
import be.kdg.platformbackend.shop.domain.GamesRepository;
import be.kdg.platformbackend.shop.domain.game.Game;
import be.kdg.platformbackend.shop.domain.game.GameGenre;
import be.kdg.platformbackend.user.domain.UserId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional
public class RecommendationsService {

    private final FacadeFindByIdOptionalUserService findByIdOptionalUserService;
    private final FacadeFriendshipService friendshipService;
    private final GamesRepository gamesRepository;

    public RecommendationsService(FacadeFindByIdOptionalUserService findByIdOptionalUserService, FacadeFriendshipService friendshipService, GamesRepository gamesRepository) {
        this.findByIdOptionalUserService = findByIdOptionalUserService;
        this.friendshipService = friendshipService;
        this.gamesRepository = gamesRepository;
    }

    public List<Game> getRecommendationsForUser(UserId userId) {
        record GameRecommendationCounter(Game game, long points) implements Comparable<GameRecommendationCounter> {
            @Override
            public int compareTo(GameRecommendationCounter o) {
                return Long.compare(o.points, points);
            }
        }
        var user = findByIdOptionalUserService.findByIdOptional(userId)
                .orElseThrow(userId::notFound);

        var allGames = gamesRepository.findAllGames();

        List<Friendship> friendships = friendshipService.getAllFriendShipsOfUser(userId);

        var friends = friendships.stream()
                .map(friendship -> friendship.getOtherFriendUserId(userId))
                .map(friendUserId ->
                        findByIdOptionalUserService.findByIdOptional(friendUserId)
                                .orElseThrow(friendUserId::notFound))
                .toList();

        var gameById = allGames.stream()
                .collect(Collectors.toMap(Game::getId, Function.identity()));


        var notOwnedGames = allGames.stream()
                .filter(game -> !user.ownsGame(game.getId()))
                .toList();

        var ownedProfiles = user.getOwnedGames().stream()
                .map(owned -> {
                    Game ownedGame = gameById.get(owned.getGameId());

                    long hours = Math.clamp(owned.getHoursPlayed(), 1L, 500L);
                    Set<GameGenre> genres = Set.copyOf(ownedGame.getGenres());
                    return new OwnedProfile(genres, hours);
                })
                .toList();

        List<GameRecommendationCounter> scored = new ArrayList<>(notOwnedGames.size());


        for (var candidate : notOwnedGames) {
            long points = scoreByGenreOverlap(candidate, ownedProfiles);

            long friendBonus = friends.stream()
                    .filter(friend -> friend.ownsGame(candidate.getId()))
                    .count() * 10L;

            long reducedPriceBonus= candidate.getReducedPrice().isNotZero()? 1L : 0L;

            scored.add(new GameRecommendationCounter(candidate, points + friendBonus + reducedPriceBonus));
        }

        return scored.stream()
                .sorted()
                .limit(10)
                .map(GameRecommendationCounter::game)
                .toList();

    }

    private record OwnedProfile(Set<GameGenre> genres, long hours) {}


    private long scoreByGenreOverlap(Game candidate, List<OwnedProfile> ownedProfiles) {
        Set<GameGenre> cand = Set.copyOf(candidate.getGenres());
        if (cand.isEmpty() || ownedProfiles.isEmpty()) return 0L;

        long total = 0L;

        for (var owned : ownedProfiles) {
            int inter = intersectionSize(cand, owned.genres());
            if (inter == 0) continue;

            int candSize = cand.size();
            int ownedSize = owned.genres().size();
            int union = candSize + ownedSize - inter;

            long candidateCoverage100 = (inter * 100L) / candSize;
            long jaccard100 = (inter * 100L) / union;


            long similarity = (2 * candidateCoverage100 + jaccard100) / 3;

            total += owned.hours() * similarity * inter;
        }

        return total / 100L;
    }

    private int intersectionSize(Set<GameGenre> a, Set<GameGenre> b) {
        // iterate over smaller set voor speed
        if (a.size() > b.size()) {
            Set<GameGenre> tmp = a;
            a = b;
            b = tmp;
        }
        int inter = 0;
        for (var g : a) {
            if (b.contains(g)) inter++;
        }
        return inter;
    }
}
