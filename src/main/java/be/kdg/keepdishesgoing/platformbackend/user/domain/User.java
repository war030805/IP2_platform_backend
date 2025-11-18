package be.kdg.keepdishesgoing.platformbackend.user.domain;

import lombok.Getter;

@Getter
public class User {
    private final UserId id;
    private String username;
    private String displayName;
    private String email;
    private String bio;
    // todo: add friends & library attributes

    public User(UserId id, String username, String displayName, String email, String bio) {
        this.id = id;
        this.username = username;
        this.displayName = displayName;
        this.email = email;
        this.bio = bio;
    }

    public void configureUsername(String username) {
        this.username = username;
    }

    public void configureDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public void configureEmail(String email) {
        this.email = email;
    }

    public void configureBio(String bio) {
        this.bio = bio;
    }
}
