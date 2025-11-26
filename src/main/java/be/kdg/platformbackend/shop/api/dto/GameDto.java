    package be.kdg.platformbackend.shop.api.dto;

    import be.kdg.platformbackend.shop.domain.Game;

    import java.math.BigDecimal;
    import java.util.List;
    import java.util.UUID;

    public record GameDto(
            UUID gameId,
            String name,
            String description,
            String image,
            List<String> genres,
            int rating,
            String status,
            BigDecimal price,
            BigDecimal reducedPrice
    ) {
        public static GameDto from(Game game){
            if(game == null) return null;

            List<String> genres = game.getGenres().stream()
                    .map(Enum::name)
                    .toList();

            return new GameDto(
                    game.getId().id(),
                    game.getName(),
                    game.getDescription(),
                    game.getImage(),
                    genres,
                    game.getRating(),
                    game.getStatus().toString(),
                    game.getPrice().amount(),
                    game.getReducedPrice().amount()
            );
        }
    }
