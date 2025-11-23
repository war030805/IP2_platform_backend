package be.kdg.platformbackend.game.domain;

import be.kdg.platformbackend.achievement.domain.achievement.Achievement;
import be.kdg.platformbackend.shared.domain.Money;
import org.jmolecules.ddd.annotation.AggregateRoot;

import java.util.List;

@AggregateRoot
public class Game {
    private GameId id;
    private String name;
    private String description;
    private String imageUrl;
    private Genre genre;
    private int rating;
    private Status status;
    private Money price;

    private List<Achievement> achievements;


    public Game(GameId id, String name, String description, String imageUrl, Genre genre, int rating, Status status,
                Money price, List<Achievement> achievements) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.imageUrl = imageUrl;
        this.genre = genre;
        this.rating = rating;
        this.status = status;
        this.price = price;
        this.achievements = achievements;
    }

    public GameId getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public Genre getGenre() {
        return genre;
    }

    public Status getStatus() {
        return status;
    }

    public int getRating() {
        return rating;
    }

    public Money getPrice() {
        return price;
    }

    public List<Achievement> getAchievements() {
        return achievements;
    }
}
