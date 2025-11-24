package be.kdg.platformbackend.user.messaging;


import be.kdg.platformbackend.shared.config.messaging.RabbitMQTopology;
import be.kdg.platformbackend.user.application.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class UserMessageHandeler {
    private static final Logger log = LoggerFactory.getLogger(UserMessageHandeler.class);

    private final UserService userService;
    private final RabbitMQTopology rabbitMQTopology;

    public UserMessageHandeler(UserService userService, RabbitMQTopology rabbitMQTopology) {
        this.userService = userService;
        this.rabbitMQTopology = rabbitMQTopology;
    }

    @RabbitListener(queues = )
    void onUpdateFoodOrderMessageReceived(FoodOrderMessageDto foodOrderMessageDto) {
        log.info("Received food order message from update food order");
        restaurantService.saveOrDeleteFoodOrder(foodOrderMessageDto.toDomain());
    }
}
