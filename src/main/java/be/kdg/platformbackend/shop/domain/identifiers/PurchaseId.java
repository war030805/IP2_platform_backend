package be.kdg.platformbackend.shop.domain.identifiers;

import be.kdg.platformbackend.shared.domain.NotFoundException;
import be.kdg.platformbackend.shared.domain.NotFoundThrower;
import com.stripe.model.checkout.Session;
import org.springframework.util.Assert;

import java.util.UUID;

import static be.kdg.platformbackend.shared.domain.NotFoundException.createNotFoundMessageFromNameAndId;

public record PurchaseId(UUID id) implements NotFoundThrower {
    public PurchaseId {
        Assert.notNull(id, "PurchaseId must not be null");
    }

    public static PurchaseId fromSession(Session session) {
        return new PurchaseId(UUID.fromString(session.getClientReferenceId()));
    }

    public static PurchaseId random() {
        return new PurchaseId(UUID.randomUUID());
    }

    @Override
    public String notFoundMessage() {
        return createNotFoundMessageFromNameAndId("Purchase", id);
    }
}
