package be.kdg.keepdishesgoing.platformbackend.user.infrastructure.jpa;

import be.kdg.keepdishesgoing.platformbackend.user.domain.User;
import be.kdg.keepdishesgoing.platformbackend.user.domain.UserId;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;

import java.util.UUID;

@Entity
@Table(name = "users")
public class JpaUserEntity {
    @Id
    @Getter
    private UUID id;
    @Column(nullable = false, unique = true)
    private String username;
    @Column
    private String displayname;
    @Column
    private String email;
    @Column
    private String bio;

    protected JpaUserEntity() {}

    public JpaUserEntity(UUID id, String username, String displayname, String email, String bio) {
        this.id = id;
        this.username = username;
        this.displayname = displayname;
        this.email = email;
        this.bio = bio;
    }

    public User toDomain(){
        return new User(new UserId(this.id), this.username, this.displayname, this.email, this.bio);
    }

    public static JpaUserEntity fromDomain(User user){
        return new JpaUserEntity(user.getId().id(), user.getUsername(), user.getDisplayName(), user.getEmail(), user.getBio());
    }

    public void update(User user) {
        this.username = user.getUsername();
        this.displayname = user.getDisplayName();
        this.email = user.getEmail();
        this.bio = user.getBio();
    }
}
