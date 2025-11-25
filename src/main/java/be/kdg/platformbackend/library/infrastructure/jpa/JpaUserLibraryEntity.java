package be.kdg.platformbackend.library.infrastructure.jpa;


import be.kdg.platformbackend.library.domain.UserLibrary;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.user.domain.User;
import jakarta.persistence.*;

@Entity
@Table(name = "user_libraries")
public class JpaUserLibraryEntity {

    @EmbeddedId
    private JpaUserLibraryId id;

    private int hoursPlayed;

    protected JpaUserLibraryEntity() {
    } // for JPA

    public JpaUserLibraryEntity(JpaUserLibraryId id, int hoursPlayed) {
        this.id = id;
        this.hoursPlayed = hoursPlayed;
    }

    public static JpaUserLibraryEntity fromDomain(UserLibrary userLibrary, User user) {
        return new JpaUserLibraryEntity(
                new JpaUserLibraryId(user.getId(),userLibrary.getGameId()),
                userLibrary.getHoursPlayed()
        );
    }

    public UserLibrary toDomain() {
        return new UserLibrary(new GameId(id.getGameId()), hoursPlayed);
    }
}
