package be.kdg.platformbackend.game.infrastructure.jpa;

import be.kdg.platformbackend.achievement.infrastructure.achievement.jpa.JpaAchievementEntity;
import be.kdg.platformbackend.game.domain.Game;
import be.kdg.platformbackend.game.domain.GameId;
import be.kdg.platformbackend.game.domain.Genre;
import be.kdg.platformbackend.game.domain.Status;
import be.kdg.platformbackend.shared.domain.Money;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "games")
public class JpaGameEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private String imageUrl;

    @Enumerated(value = EnumType.STRING)
    @Column(nullable = false)
    private Genre genre;

    private int rating;

    @Enumerated(value = EnumType.STRING)
    @Column(nullable = false)
    private Status status;

    @Column(nullable = false)
    private BigDecimal price;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    @JoinColumn(name = "game_id")
    private List<JpaAchievementEntity> achievements;

    protected JpaGameEntity() {
    } // for JPA

    public JpaGameEntity(UUID id, String name, String description, String imageUrl, Genre genre, int rating, Status status,
                         List<JpaAchievementEntity> achievements, BigDecimal price) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.imageUrl = imageUrl;
        this.genre = genre;
        this.rating = rating;
        this.status = status;
        this.achievements = achievements;
        this.price = price;
    }

    public static JpaGameEntity fromDomain(Game game) {
        return new JpaGameEntity(
                game.getId().id(),
                game.getName(),
                game.getDescription(),
                game.getImageUrl(),
                game.getGenre(),
                game.getRating(),
                game.getStatus(),
                game.getAchievements().stream()
                        .map(JpaAchievementEntity::fromDomain)
                        .toList(),
                game.getPrice().amount()
        );
    }


    public Game toDomain() {
        return new Game(
                new GameId(id),
                name,
                description,
                imageUrl,
                genre,
                rating,
                status,
                new Money(price),
                achievements.stream()
                        .map(JpaAchievementEntity::toDomain)
                        .toList()
        );
    }
}
