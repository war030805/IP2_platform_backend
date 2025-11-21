package be.kdg.keepdishesgoing.platformbackend.shop.infrasturcture.jpa.game;


import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name="games")
public class JpaGameEntity {
    @Id
    private UUID id;
    @Column(nullable=false)
    private String name;
    @Column(nullable=false)
    private String description;
    @Column(nullable=true)
    private String image;
    @Column(nullable=false)
    private String genre;
    @Column(nullable=false)
    private int rating;
    @Column(nullable=false)
    private String status;
    @Column(nullable=false)
    private BigDecimal price;
    @Column(nullable=true)
    private BigDecimal reducedPrice;

    @OneToMany(mappedBy = "game", fetch = FetchType.EAGER, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<JpaAchievementEntity> achievements;

    public JpaGameEntity() {
    }
}
