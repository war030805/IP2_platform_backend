package be.kdg.platformbackend.shop.domain.game;

import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import lombok.Getter;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

import java.util.List;

@Getter
@AggregateRoot
public class Game {
    @Identity
    @Getter
    private final GameId id;

    @Getter
    private String name;

    @Getter
    private String description;

    @Getter
    private String image;

    @Getter
    private List<GameGenre> genres;

    @Getter
    private int rating; //todo: beter maken MAX 5 ofzo?

    @Getter
    private GameStatus status;

    @Getter
    private Money price;

    @Getter
    private Money reducedPrice;

    @Getter
    private String backendStartUrl;

    @Getter
    private String frontendStartUrl;

    @Getter
    private int maxPlayers, minPlayers;

    public Game(GameId id, String name, String description, String image, List<GameGenre> genres, int rating,
                GameStatus status, Money price, Money reducedPrice, String backendStartUrl, String frontendStartUrl, int maxPlayers, int minPlayers) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.image = image;
        this.genres = genres;
        this.rating = rating;
        this.status = status;
        this.price = price;
        this.reducedPrice = reducedPrice;
        this.backendStartUrl = backendStartUrl;
        this.frontendStartUrl = frontendStartUrl;
        this.maxPlayers = maxPlayers;
        this.minPlayers = minPlayers;
    }
}
