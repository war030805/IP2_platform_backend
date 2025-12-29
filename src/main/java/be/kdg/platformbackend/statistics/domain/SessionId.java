package be.kdg.platformbackend.statistics.domain;

import be.kdg.platformbackend.shared.domain.NotFoundException;
import org.springframework.util.Assert;

import java.util.UUID;

public record SessionId(UUID id) {
    public SessionId {
        Assert.notNull(id, "SessionId must not be null");
    }

    public static SessionId random() {
        return new SessionId(UUID.randomUUID());
    }

    public static SessionId createFromString(String s) {
        return new SessionId(UUID.fromString(s));
    }

    public NotFoundException notFound() {
        return new NotFoundException("Session with id [ "+ id +" ]  not found");
    }
}
