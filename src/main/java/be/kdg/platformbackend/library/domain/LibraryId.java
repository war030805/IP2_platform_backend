package be.kdg.platformbackend.library.domain;

import org.springframework.util.Assert;

import java.util.UUID;

public record LibraryId (UUID id) {
    public LibraryId {
        Assert.notNull(id, "id must not be null");
    }
}
