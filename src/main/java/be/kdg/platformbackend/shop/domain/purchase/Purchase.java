package be.kdg.platformbackend.shop.domain.purchase;

import be.kdg.platformbackend.shop.domain.game.Game;
import be.kdg.platformbackend.shop.domain.game.Money;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.shop.domain.identifiers.PurchaseId;
import be.kdg.platformbackend.user.domain.UserId;
import lombok.Getter;
import org.jmolecules.ddd.annotation.Entity;
import org.jmolecules.ddd.annotation.Identity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Stream;

@Entity
public class Purchase {
    @Identity
    @Getter
    private final PurchaseId id;

    @Getter
    private final UserId userId;

    @Getter
    private final List<GameId> gameIds;

    @Getter
    private final LocalDateTime purchaseDate;

    @Getter
    private final Money totalPrice;

    @Getter
    private boolean completed;
    public Purchase(PurchaseId id, UserId userId, List<GameId> gameIds, LocalDateTime purchaseDate, Money totalPrice, boolean completed) {
        this.id = id;
        this.userId = userId;
        this.gameIds = gameIds;
        this.purchaseDate = purchaseDate;
        this.totalPrice = totalPrice;
        this.completed=completed;
    }

    public static Money calculateTotalPrice(List<Game> games) {
        BigDecimal total = games.stream()
                .map(game -> {
                    if (game.getReducedPrice() != null && game.getReducedPrice().amount() != null) {
                        return game.getReducedPrice().amount();
                    } else if (game.getPrice() != null && game.getPrice().amount() != null) {
                        return game.getPrice().amount();
                    } else {
                        return BigDecimal.ZERO;
                    }
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new Money(total);
    }

    public void complete() {
        completed=true;
    }

    public void isBuyer(UserId userId) {
        if (!userId.equals(this.userId)) {
            throw new PurchaseException(String.format("%s is not buyer", userId.id()));
        }
    }
}