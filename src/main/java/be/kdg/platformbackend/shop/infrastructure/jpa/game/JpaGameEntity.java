package be.kdg.platformbackend.shop.infrastructure.jpa.game;


import be.kdg.platformbackend.shop.domain.Game;
import be.kdg.platformbackend.shop.domain.GameGenre;
import be.kdg.platformbackend.shop.domain.GameStatus;
import be.kdg.platformbackend.shop.domain.Money;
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
    @Column(nullable=false)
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

    @OneToMany(mappedBy = "game", fetch = FetchType.EAGER, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<JpaAchievementEntity> achievements;

    public JpaGameEntity() {
    }

    public static Game toDomain(JpaGameEntity jpaGameEntity) {
        Game gameDomainEntity = new Game(
                new GameId(jpaGameEntity.id),
                jpaGameEntity.name,
                jpaGameEntity.description,
                jpaGameEntity.image,
                jpaGameEntity.genres,
                jpaGameEntity.rating,
                jpaGameEntity.status,
                new Money(jpaGameEntity.price),
                new Money(jpaGameEntity.reducedPrice),
                jpaGameEntity.achievements.stream()
                        .map(JpaAchievementEntity::toDomain)
                        .toList()
        );

        return gameDomainEntity;
    };
}
