package be.kdg.platformbackend.user.domain;

import be.kdg.platformbackend.shared.domain.NotFoundException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.util.Assert;

import java.util.UUID;

public record UserId(UUID id) {
    public UserId{
        Assert.notNull(id, "User id must not be null");
    }

    public static UserId random() {
        return new UserId(UUID.randomUUID());
    }

    public static UserId createFromString(String subject) {
        return new UserId(UUID.fromString(subject));
    }

    public static UserId createFromToken(Jwt token) {
        return createFromString(token.getTokenValue());
    }

    public NotFoundException notFound() {
        return new NotFoundException("User with id [ "+ id +" ]  not found");
    }
}
