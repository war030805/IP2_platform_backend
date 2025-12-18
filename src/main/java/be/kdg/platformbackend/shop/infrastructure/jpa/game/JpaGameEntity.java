package be.kdg.platformbackend.shop.infrastructure.jpa.game;


import be.kdg.platformbackend.shop.domain.game.Game;
import be.kdg.platformbackend.shop.domain.game.GameGenre;
import be.kdg.platformbackend.shop.domain.game.GameStatus;
import be.kdg.platformbackend.shop.domain.game.Money;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import jakarta.persistence.*;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name="games")
public class JpaGameEntity {
    @Id
    @Getter
    private UUID id;
    @Column(nullable=false, unique = true)
    private String name;
    @Column(nullable=false)
    private String description;
    @Column(nullable=true)
    private String image;
    @ElementCollection(targetClass = GameGenre.class, fetch = FetchType.EAGER)
    @Enumerated(EnumType.STRING)
    @Column(name = "genre")
    @CollectionTable(name = "game_genres", joinColumns = @JoinColumn(name = "game_id"))
    private List<GameGenre> genres;
    @Column(nullable=false)
    private int rating;
    @Enumerated(value = EnumType.STRING)
    private GameStatus status;
    @Column(nullable=false)
    private BigDecimal price;
    @Column(nullable=true)
    private BigDecimal reducedPrice;
    @Column(nullable=true)
    private String backendStartUrl;
    @Column(nullable=true)
    private String frontendStartUrl;

    @OneToMany(mappedBy = "game", fetch = FetchType.EAGER, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<JpaAchievementEntity> achievements;

    private int minPlayers;
    private int maxPlayers;

    public JpaGameEntity() {
    }

    public JpaGameEntity(UUID id, String name, String description, String image, List<GameGenre> genres, int rating,
                         GameStatus status, BigDecimal price, BigDecimal reducedPrice, String backendStartUrl, String frontendStartUrl,
                         int maxPlayers, int minPlayers) {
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

    public JpaGameEntity(UUID id, String name, String description, String image, List<GameGenre> genres,
                         int rating, GameStatus status, BigDecimal price, BigDecimal reducedPrice,
                         List<JpaAchievementEntity> achievements, int minPlayers, int maxPlayers) {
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
        this.minPlayers = minPlayers;
        this.maxPlayers = maxPlayers;
    }

    public JpaGameEntity(UUID id, String name, String description, String image, List<GameGenre> genres, int rating, GameStatus status, BigDecimal price, BigDecimal reducedPrice, String backendStartUrl, String frontendStartUrl, List<JpaAchievementEntity> achievements, int minPlayers, int maxPlayers) {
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
        this.achievements = achievements;
        this.minPlayers = minPlayers;
        this.maxPlayers = maxPlayers;
    }

    public static Game toDomain(JpaGameEntity jpaGameEntity) {
        return new Game(
                new GameId(jpaGameEntity.id),
                jpaGameEntity.name,
                jpaGameEntity.description,
                jpaGameEntity.image,
                jpaGameEntity.genres,
                jpaGameEntity.rating,
                jpaGameEntity.status,
                new Money(jpaGameEntity.price),
                new Money(jpaGameEntity.reducedPrice),
                jpaGameEntity.backendStartUrl,
                jpaGameEntity.frontendStartUrl,
                jpaGameEntity.maxPlayers,
                jpaGameEntity.minPlayers,
                jpaGameEntity.achievements.stream().map(JpaAchievementEntity::toDomain).toList()
        );
    }

    public static JpaGameEntity fromDomain(Game game) {
        List<JpaAchievementEntity> achievementEntities = game.getAchievements().stream()
                .map(JpaAchievementEntity::fromDomain) // Game = null voorlopig
                .toList();

        // Nieuwe JPA-game entity aanmaken
        JpaGameEntity jpaGame = new JpaGameEntity(
                game.getId().id(),
                game.getName(),
                game.getDescription(),
                game.getImage(),
                game.getGenres(),
                game.getRating(),
                game.getStatus(),
                game.getPrice().amount(),
                game.getReducedPrice().amount(),
                game.getBackendStartUrl(),
                game.getFrontendStartUrl(),
                achievementEntities,
                game.getMinPlayers(),
                game.getMaxPlayers()
        );

        // Game instellen op alle achievements zodat JPA de relatie correct opslaat
        achievementEntities.forEach(a -> a.setGame(jpaGame));

        return jpaGame;
    }
}
