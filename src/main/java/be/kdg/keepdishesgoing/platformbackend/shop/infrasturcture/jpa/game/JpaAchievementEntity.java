package be.kdg.keepdishesgoing.platformbackend.shop.infrasturcture.jpa.game;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "achievements")
public class JpaAchievementEntity {
    @Id
    private UUID id;
    @Column(nullable = false)
    private String name;
    @Column(nullable = false)
    private String description;
    @Column(nullable = false)
    private int maxProgress;
    @Column(nullable = false)
    private int points;

    @ManyToOne
    @JoinColumn(name = "game_id", nullable = false)
    private JpaGameEntity game;

    public JpaAchievementEntity() {
    }
}
