package be.kdg.platformbackend.user.domain;

import be.kdg.platformbackend.library.domain.UserLibrary;
import lombok.Getter;

import java.util.List;

@Getter
public class User {
    private final UserId id;
    private String username;
    private String displayName;
    private String email;
    private String bio;
    // todo: add friends & library attribute

    private List<UserLibrary> userLibraries;

    public User(UserId id, String username, String displayName, String email, String bio,
                List<UserLibrary> userLibraries) {
        this.id = id;
        this.username = username;
        this.displayName = displayName;
        this.email = email;
        this.bio = bio;
        this.userLibraries = userLibraries;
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
