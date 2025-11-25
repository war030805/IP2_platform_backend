package be.kdg.platformbackend.shop.domain;


import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import lombok.Getter;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

import java.util.ArrayList;
import java.util.List;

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
    private final List<Achievement> achievements;

    public Game(GameId id, String name, String description, String image, List<GameGenre> genres, int rating,
                GameStatus status, Money price, Money reducedPrice) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.image = image;
        this.genres = genres;
        this.rating = rating;
        this.status = status;
        this.price = price;
        this.reducedPrice = reducedPrice;
        this.achievements = new ArrayList<>();
    }

    public Game(GameId id, String name, String description, String image, List<GameGenre> genres, int rating, GameStatus
            status, Money price, Money reducedPrice, List<Achievement> achievements) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.image = image;
        this.genres = genres;
        this.rating = rating;
        this.status = status;
        this.price = price;
        this.reducedPrice = reducedPrice;
        this.achievements = achievements;
    }
}
