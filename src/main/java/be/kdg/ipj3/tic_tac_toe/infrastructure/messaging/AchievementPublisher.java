package be.kdg.ipj3.tic_tac_toe.infrastructure.messaging;

import be.kdg.ipj3.tic_tac_toe.api.AchievementUnlockedMessage;
import be.kdg.ipj3.tic_tac_toe.domain.events.AchievementUnlockedEvent;
import be.kdg.ipj3.tic_tac_toe.infrastructure.messaging.config.RabbitMQTopology;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class AchievementPublisher {
    private static final Logger log = LoggerFactory.getLogger(AchievementPublisher.class);
    private final RabbitTemplate rabbitTemplate;

    public AchievementPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }


    public void publish(AchievementUnlockedMessage message) {

        log.info("Publishing achievement event: {} for game {}", message.achievementCode(), message.gameName());

        rabbitTemplate.convertAndSend(
                RabbitMQTopology.GAME_EVENTS_EXCHANGE,
                RabbitMQTopology.ACHIEVEMENT_ROUTING_KEY,
                message
        );

        log.info("Achievement event published successfully");
    }
}

