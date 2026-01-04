# Vapor - Game Registration

To communicate with Vapor platform, you'll need to send messages with RabbitMQ. 

Below you will find a full guide from setting up the messaging config, to sending the correct message.

---

## Basic Messaging configuration - RabbitMQ

If you're not familiar with RabbitMQ in this chapter we will cover a full guide on how to set up RabbitMQ to send messages to Vapor.

### Needed Dependencies

Within Vapor, we're working with RabbitMQ.

Following dependency is needed:

````kotlin
    implementation("org.springframework.boot:spring-boot-starter-amqp")
````

This needs to be added to your `build.gradle.kts` or wherever you manage your dependencies.

### RabbitMQConfig

Following class make it possible for RabbitMQ to receive and send objects:

````java
@Configuration
public class RabbitMQConfig {
    @Bean
    SimpleRabbitListenerContainerFactory simpleRabbitListenerContainerFactory(ConnectionFactory connectionFactory) {
        SimpleRabbitListenerContainerFactory simpleRabbitListenerContainerFactory = new SimpleRabbitListenerContainerFactory();
        simpleRabbitListenerContainerFactory.setConnectionFactory(connectionFactory);
        simpleRabbitListenerContainerFactory.setMessageConverter(jacksonJsonMessageConverter());
        return simpleRabbitListenerContainerFactory;
    }

    @Bean
    RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jacksonJsonMessageConverter());
        return template;
    }

    @Bean
    JacksonJsonMessageConverter jacksonJsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
````

### MessagePublisher

Every message starts from a publisher. A publisher needs to know what the message is (`Object message`) and where it needs to go (`String exchange` and `String routingKey`)

We will first create an interface `MessagePublisher`

````java
public interface MessagePublisher {
    void publish(String exchange, String routingKey, Object message);
}
````

This will allow us to create a RabbitMQMessagePublisher and still leaves flexibility to add another messaging technology

### RabbitMQMessagePublisher

We can now implement this interface for our `RabbitMQMessagePublisher`

````java
    @Component
    public class RabbitMQMessagePublisher implements MessagePublisher{
    private final RabbitTemplate rabbitTemplate;

    public RabbitMQMessagePublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @Override
    public void publish(String exchange, String routingKey, Object message) {
        rabbitTemplate.convertAndSend(exchange, routingKey, message);
    }
}
````

This class will allow us to create a publisher and send messages to Vapor's messaging service.

### MessagingProperties

Like explained before, to send a message we of cource need to know here it needs to go.

For this we will configure a `MessagingProperties` that will read the necessary values out of our `application.properties`.

````java
@Component
@Getter
@Setter
@ConfigurationProperties(prefix = "messaging.platform")
public class GameMessagingProperties {
    
}
````

We will leave this empty for now.

You have now succesfully set up a basic RabbitMQ messaging system to send messages.

We will use this configuration to send messages to Vapor

---

## Communicate with the Vapor platform

Following set-up will use 'Localhost' as back-up configuration. 

Please use the same environment-variable names (and property-names) as described in this tutorial.

### RabbitMQ basic properties

First we will need to add some basic properties to connect to the messaging-service.

Following needs to be added to your `application.properties`:

`````properties
spring.rabbitmq.host=${RABBITMQ_HOST:localhost}
spring.rabbitmq.port=${RABBITMQ_PORT:5673}
spring.rabbitmq.username=${RABBITMQ_USERNAME:user}
spring.rabbitmq.password=${RABBITMQ_PASSWORD:password}

messaging.platform.exchange=platform-exchange
`````

### Registering your game to the platform

To register your game to the Vapor platform we will first need to set the correct properties.

After the properties are set we will need to send the message with the correct object.

#### Game properties

When registering a game to vapor we require a few properties to set for the game

This is an example of a `Tic Tac Toe game`

Please configure these in your `application.properties`:

````properties
# Game properties
game.id=04a8b83f-776e-4d8e-9153-bc563b4d5098
game.name=Tic Tac Toe
game.description=Classic Tic Tac Toe game
game.image=https://upload.wikimedia.org/wikipedia/commons/3/32/Tic_tac_toe.svg
game.genre=STRATEGY
game.rating=4
game.status=AVAILABLE
game.price=5
game.reduced-price=0
game.backend-url=${your.backend.webhook.url}/api/games/create
game.frontend-url=${FRONTEND_PORT:http://localhost:5174}
game.max-players=2
game.min-players=2
````
Possible genres are: `ACTION, ADVENTURE, SCIFI, RPG,STRATEGY,SHOOTER,SPORTS,RACING,PUZZLE, FIGHTING`

Possible status: `AVAILABLE, COMING_SOON, UNREGISTERED`

For game id, please choose a randomly generated UUID.

To access these properties we recommend making a `GameProperties` class.

````java
@Component
@Getter
@Setter
@ConfigurationProperties(prefix = "game")
public class GameProperties {
    private UUID id;
    private String name;
    private String description;
    private String image;
    private List<String> genre;
    private int rating;
    private String status;
    private BigDecimal price;
    private BigDecimal reducedPrice;
    private String backendUrl;
    private String frontendUrl;
    private int maxPlayers;
    private int minPlayers;
}
````

#### Messaging properties

In the `application.properties` we add the following:

````properties
messaging.platform.gameregistration.key=gameRegistration_key
messaging.platform.gameregistration.queue=gameRegistration_queue
````

To access these values we will have to add them to our `MessageProperties`:
````java
@Component
@Getter
@Setter
@ConfigurationProperties(prefix = "messaging.platform")
public class MessagingProperties {
    private String exchange;
    private GameRegistration gameRegistration;

    @Getter
    @Setter
    public static class GameRegistration {
        private String key;
        private String queue;
    }
}

````

#### Creating correct object to send 

We now know where to send our message, but we still need to make what we will send.

For our game we will use a `GameRegistrationEventDto`:

````java
public record GameRegistrationEventDto(
        UUID id,
        String name,
        String description,
        String image,
        List<String> genre,
        int rating,
        String status,
        BigDecimal price,
        BigDecimal reducedPrice,
        String backendUrl,
        String frontendUrl,
        int maxPlayers,
        int minPlayers,
        List<AchievementRegistrationEventDto> achievements
) {}
````

Your game's achievement can be sent using our `AchievementRegistrationEventDto`

````java
public record AchievementRegistrationEventDto(
        UUID id, 
        UUID gameId, 
        String name, 
        String description, 
        int points, 
        int maxProgress, 
        AchievementType type
) {}
````

For `AchievementType` you can choose between:
````java
public enum AchievementType {
    DEFAULT,
    WIN,
    LOSE,
    DRAW,
    PLAY
}
````

#### Sending a message (publisher)

Now that we have our message and where to send it, we now need to actually send it.

We will do this via a `GameRegistrationPublisher` :

`````java
@Component
public class GameRegistrationPublisher {
    private final RabbitMQMessagePublisher rabbitMQMessagePublisher;
    private final AchievementService achievementService;
    private final GameProperties gameProperties;
    private final MessagingProperties gameMessagingProperties;

    public GameRegistrationPublisher(RabbitMQMessagePublisher rabbitMQMessagePublisher, AchievementService achievementService, GameProperties gameProperties, MessagingProperties gameMessagingProperties) {
        this.rabbitMQMessagePublisher = rabbitMQMessagePublisher;
        this.achievementService = achievementService;
        this.gameProperties = gameProperties;
        this.gameMessagingProperties = gameMessagingProperties;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void onStartup() {

        List<AchievementRegistrationEventDto> achievements =
                achievementService.getAllAchievements()
                        .stream()
                        .map(achievement -> new AchievementRegistrationEventDto(
                                achievement.getAchievementId().id(),
                                gameProperties.getId(),
                                achievement.getName(),
                                achievement.getDescription(),
                                achievement.getPoints(),
                                achievement.getMaxProgress(),
                                achievement.getAchievementType()
                        ))
                        .toList();

        GameRegistrationEventDto event = new GameRegistrationEventDto(
                gameProperties.getId(),
                gameProperties.getName(),
                gameProperties.getDescription(),
                gameProperties.getImage(),
                gameProperties.getGenre(),
                gameProperties.getRating(),
                gameProperties.getStatus(),
                gameProperties.getPrice(),
                gameProperties.getReducedPrice(),
                gameProperties.getBackendUrl(),
                gameProperties.getFrontendUrl(),
                gameProperties.getMaxPlayers(),
                gameProperties.getMinPlayers(),
                achievements
        );

        rabbitMQMessagePublisher.publish(
                gameMessagingProperties.getExchange(),
                gameMessagingProperties.getGameRegistration().getKey(),
                event
        );
    }
}
`````

This publisher will send a message when the spring application has started up.