package be.kdg.platformbackend.chat.domain;

import be.kdg.platformbackend.shared.domain.NotFoundException;
import be.kdg.platformbackend.shared.domain.NotFoundThrower;
import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

import java.util.UUID;

@ValueObject
public record MessageId(UUID id) implements NotFoundThrower {
    public MessageId {
        Assert.notNull(id, "Id cannot be null");
    }

    public static MessageId random() {
        return new MessageId(UUID.randomUUID());
    }

    @Override
    public String notFoundMessage() {
        return NotFoundException.createNotFoundMessageFromNameAndId("message", id);
    }
}