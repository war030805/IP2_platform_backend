package be.kdg.platformbackend.user.domain;

import be.kdg.platformbackend.shared.domain.NotFoundException;
import org.springframework.security.oauth2.jwt.Jwt;
import be.kdg.platformbackend.shared.domain.NotFoundThrower;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.util.Assert;

import java.util.UUID;

public record UserId(UUID id) implements NotFoundThrower {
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
        return createFromString(token.getSubject());
    }

    public static UserId fromToken(Jwt token) {
        return createFromToken(token);
    }

    @Override
    public String notFoundMessage() {
        return "User with id [ "+ id +" ]  not found";
    }
}
