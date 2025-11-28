package be.kdg.platformbackend.shop.infrastructure.jpa.game;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface JpaAchievementsRepository extends JpaRepository<JpaAchievementEntity, Integer> {
    @Query("""
            SELECT a
            FROM JpaAchievementEntity a
                        JOIN a.game g
                                    WHERE a.game.id= :id
            """)
    List<JpaAchievementEntity> findAllByGameId(UUID id);
}
