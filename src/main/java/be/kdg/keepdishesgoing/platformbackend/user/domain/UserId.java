package be.kdg.keepdishesgoing.platformbackend.user.domain;

import org.springframework.util.Assert;

import java.util.UUID;

public record UserId(UUID id) {
    public UserId{
        Assert.notNull(id, "User id must not be null");
    }
}
