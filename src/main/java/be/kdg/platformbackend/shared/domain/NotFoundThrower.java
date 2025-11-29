package be.kdg.platformbackend.shared.domain;

public interface NotFoundThrower {
    default NotFoundException notFound() {
        return new NotFoundException(notFoundMessage());
    }

    String notFoundMessage();

}
