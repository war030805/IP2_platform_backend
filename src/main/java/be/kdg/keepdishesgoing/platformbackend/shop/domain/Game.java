package be.kdg.keepdishesgoing.platformbackend.shop.domain;

import be.kdg.keepdishesgoing.platformbackend.shop.domain.identifiers.GameId;
import lombok.Getter;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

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
    private GameGenre genre;

    @Getter
    private int rating;

    @Getter
    private GameStatus status;

    @Getter
    private Money price;

    @Getter
    private Money reducedPrice;

    public Game(GameId id, String name, String description, String image, GameGenre genre, int rating, GameStatus status, Money price, Money reducedPrice) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.image = image;
        this.genre = genre;
        this.rating = rating;
        this.status = status;
        this.price = price;
        this.reducedPrice = reducedPrice;
    }
}
