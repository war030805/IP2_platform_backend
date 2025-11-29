package be.kdg.platformbackend.shared.domain;

/**
 * een interface dat gemakkelijk een NotFoundException kan aanmaken via de notFoundMessage
 */
public interface NotFoundThrower {
    default NotFoundException notFound() {
        return new NotFoundException(notFoundMessage());
    }

    String notFoundMessage();

}
