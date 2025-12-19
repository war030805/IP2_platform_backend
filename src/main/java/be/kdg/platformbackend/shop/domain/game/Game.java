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
    private final GameId id;

    private String name;

    private String description;

    private String image;

    private List<GameGenre> genres;

    private int rating; //todo: beter maken MAX 5 ofzo?

    private GameStatus status;

    private Money price;

    private Money reducedPrice;

    private String backendStartUrl;

    private String frontendStartUrl;

    private int maxPlayers, minPlayers;

    private List<Achievement> achievements;

    public Game(GameId id, String name, String description, String image, List<GameGenre> genres, int rating,
                GameStatus status, Money price, Money reducedPrice, String backendStartUrl, String frontendStartUrl, int maxPlayers, int minPlayers, List<Achievement> achievements) {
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
        this.achievements = achievements;
    }
}
